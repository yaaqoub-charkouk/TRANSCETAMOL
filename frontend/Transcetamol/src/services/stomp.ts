import { Client } from "@stomp/stompjs";
import keycloak from "./keycloak";

export function createStompClient(brokerUrl: string) {
  const client = new Client({
    brokerURL: brokerUrl,
  });
  client.beforeConnect = async () => {
    try {
      await keycloak.updateToken(30);
    } catch {
      await client.deactivate();
      return;
    }
    if (!keycloak.token) {
      await client.deactivate();
      return;
    }
    client.connectHeaders = {
      Authorization: `Bearer ${keycloak.token}`,
    };
  };
  return client;
}
