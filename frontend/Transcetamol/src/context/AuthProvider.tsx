import { useEffect, useState } from "react";
import { AuthContext, useAuth } from "./AuthContext";
import keycloak from "../services/keycloak";
import Loader from "../components/ui/Loader";
import { type Role, ROLES, type User } from "../types";
import { createStompClient } from "../services/stomp";
import type { Client } from "@stomp/stompjs";
import { WebSocketContext } from "./WebSocketContext";
import ChatMessageListener from "../components/features/chat/ChatMessageListener";

let keycloakInitialized = false;
const mockAuthEnabled =
  import.meta.env.DEV && import.meta.env.VITE_MOCK_AUTH !== "false";
const mockRoleKey = "transcetamol.mock-role";
const mockUser: User = {
  id: "mock-user-id",
  username: "demo.patient",
  firstName: "Demo",
  lastName: "User",
  email: "demo@transcetamol.test",
  profileCompleted: true,
};

const ROLE_PRIORITY: Role[] = [
  ROLES.ADMIN,
  ROLES.DOCTOR,
  ROLES.DOCTOR_APPLICANT,
  ROLES.SECRETARY,
  ROLES.PATIENT,
];

function resolveRole(roles: string[]): Role | null {
  return ROLE_PRIORITY.find((candidate) => roles.includes(candidate)) ?? null;
}

function readKeycloakSession(): {
  token: string | undefined;
  role: Role | null;
} {
  return {
    token: keycloak.token,
    role: resolveRole(keycloak.realmAccess?.roles ?? []),
  };
}

export function WebSocketProvider({ children }: { children: React.ReactNode }) {
  const { isAuthenticated, user, isMockAuth } = useAuth();
  const [connectedClient, setConnectedClient] = useState<Client | null>(null);

  const userId = user?.id;
  useEffect(() => {
    if (!isAuthenticated || !userId || isMockAuth) return;

    const wsUrl = new URL("/ws", import.meta.env.VITE_API_GATEWAY_URL);
    wsUrl.protocol = wsUrl.protocol === "https:" ? "wss:" : "ws:";
    const client = createStompClient(wsUrl.href);
    client.onConnect = () => setConnectedClient(client);
    client.onWebSocketClose = () => setConnectedClient(null);
    client.activate();

    return () => {
      client.onConnect = () => {};
      client.onWebSocketClose = () => {};
      setConnectedClient(null);
      void client.deactivate();
    };
  }, [isAuthenticated, userId, isMockAuth]);
  return (
    <WebSocketContext.Provider value={{ client: connectedClient }}>
      {children}
    </WebSocketContext.Provider>
  );
}

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [isAuthenticated, setIsAuthenticated] = useState(mockAuthEnabled);
  const [isInitialized, setIsInitialized] = useState(mockAuthEnabled);
  const [user, setUser] = useState<User | null>(
    mockAuthEnabled ? mockUser : null,
  );
  const [session, setSession] = useState<{
    //trigger re-render when we refresh token
    token: string | undefined;
    role: Role | null;
  }>({
    token: undefined,
    role: null,
  });
  const [mockRole, setMockRole] = useState<Role>(() => {
    if (!mockAuthEnabled) return ROLES.PATIENT;
    const savedRole = localStorage.getItem(mockRoleKey);
    if (savedRole === ROLES.ADMIN) return ROLES.ADMIN;
    return savedRole === ROLES.DOCTOR ? ROLES.DOCTOR : ROLES.PATIENT;
  });

  useEffect(() => {
    if (mockAuthEnabled) return;
    if (keycloakInitialized) return;
    keycloakInitialized = true;

    keycloak
      .init({
        onLoad: "check-sso",
        silentCheckSsoRedirectUri:
          window.location.origin + "/silent-check-sso.html",
      })
      .then((authenticated) => {
        setIsAuthenticated(authenticated);
        if (authenticated && keycloak.tokenParsed) {
          setSession(readKeycloakSession());
          setUser({
            id: keycloak.tokenParsed.sub!,
            email: keycloak.tokenParsed.email,
            firstName: keycloak.tokenParsed.given_name,
            lastName: keycloak.tokenParsed.family_name,
            username: keycloak.tokenParsed.preferred_username,
          });
        } else {
          setSession({ token: undefined, role: null });
        }
      })
      .catch((err) => {
        console.log("Failed to initialize keycloak", err);
      })
      .finally(() => {
        setIsInitialized(true);
      });
    keycloak.onTokenExpired = () => {
      keycloak
        .updateToken(30)
        .then(() => {
          setSession(readKeycloakSession());
        })
        .catch(() => {
          console.error("Failed to refresh token");
          keycloak.logout();
        });
    };
  }, []);

  if (!isInitialized) {
    return <Loader />;
  }

  const role: Role | null = mockAuthEnabled ? mockRole : session.role;
  const token = mockAuthEnabled ? "mock-token" : session.token;

  const refreshSession = async (): Promise<Role | null> => {
    if (mockAuthEnabled) return mockRole;
    try {
      await keycloak.updateToken(-1);
      const nextSession = readKeycloakSession();
      setSession(nextSession);
      return nextSession.role;
    } catch (err) {
      console.error("Failed to refresh token", err);
      return null;
    }
  };

  const selectMockRole = (nextRole: Role) => {
    setMockRole(nextRole);
    localStorage.setItem(mockRoleKey, nextRole);
  };
  return (
    <AuthContext.Provider
      value={{
        isAuthenticated,
        isMockAuth: mockAuthEnabled,
        token,
        role,
        isLoading: !isInitialized,
        user: user,
        login: (options) =>
          mockAuthEnabled ? setIsAuthenticated(true) : keycloak.login(options),
        register: (options) => keycloak.register(options),
        logout: (options) =>
          mockAuthEnabled
            ? setIsAuthenticated(false)
            : keycloak.logout(options),
        ...(mockAuthEnabled ? { setMockRole: selectMockRole } : {}),
        refreshSession,
      }}
    >
      <WebSocketProvider>
        <ChatMessageListener />
        {children}
      </WebSocketProvider>
    </AuthContext.Provider>
  );
}
