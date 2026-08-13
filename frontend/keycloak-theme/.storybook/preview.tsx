import type { Preview } from "@storybook/react-vite";
import AuthRoleProvider from "../src/login/AuthRoleContext";
import "../src/index.css";

const preview: Preview = {
  parameters: {
    controls: {
      matchers: {
        color: /(background|color)$/i,
        date: /Date$/i,
      },
    },
  },
  decorators: [
    (Story) => (
      <AuthRoleProvider>
        <Story />
      </AuthRoleProvider>
    ),
  ],
};

export default preview;
