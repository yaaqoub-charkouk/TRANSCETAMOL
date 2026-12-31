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
          setUser({
            id: keycloak.tokenParsed.sub!,
            email: keycloak.tokenParsed.email,
            firstName: keycloak.tokenParsed.given_name,
            lastName: keycloak.tokenParsed.family_name,
            username: keycloak.tokenParsed.preferred_username,
          });
        }
      })
      .catch((err) => {
        console.log("Failed to initialize keycloak", err);
      })
      .finally(() => {
        setIsInitialized(true);
      });
    keycloak.onTokenExpired = () => {
      keycloak.updateToken(30).catch(() => {
        console.error("Failed to refresh token");
        keycloak.logout();
      });
    };
  }, []);

  if (!isInitialized) {
    return <Loader />;
  }
  const userRoles = keycloak.realmAccess?.roles || [];
  const validRoles = Object.values(ROLES) as Role[];
  const role = (
    mockAuthEnabled
      ? mockRole
      : userRoles.find((r) => validRoles.includes(r as Role))
  ) as Role | null;
  const selectMockRole = (nextRole: Role) => {
    setMockRole(nextRole);
    localStorage.setItem(mockRoleKey, nextRole);
  };
  return (
    <AuthContext.Provider
      value={{
        isAuthenticated,
        isMockAuth: mockAuthEnabled,
        token: mockAuthEnabled ? "mock-token" : keycloak.token,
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
      }}
    >
      <WebSocketProvider>
        <ChatMessageListener />
        {children}
      </WebSocketProvider>
    </AuthContext.Provider>
  );
}
