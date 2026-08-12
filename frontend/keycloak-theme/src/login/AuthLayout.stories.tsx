import type { Meta, StoryObj } from "@storybook/react";
import AuthLayout from "./AuthLayout";
import Input from "../components/ui/Input";
import Button from "../components/ui/Button";

const meta: Meta<typeof AuthLayout> = {
  title: "login/AuthLayout",
  component: AuthLayout,
};

export default meta;

type Story = StoryObj<typeof AuthLayout>;

export const Default: Story = {
  render: () => (
    <AuthLayout>
      <div className="w-full max-w-md space-y-6">
        <div className="space-y-2 text-center">
          <h2 className="font-heading text-3xl font-bold">Welcome back</h2>
          <p className="text-sm text-ink/60">
            Enter your credentials to access your account
          </p>
        </div>
        <form className="space-y-4" onSubmit={(e) => e.preventDefault()}>
          <Input label="Email address" type="email" placeholder="john@example.com" />
          <Input label="Password" type="password" />
          <Button variant="primary" size="md" className="w-full justify-center">
            Sign in
          </Button>
        </form>
      </div>
    </AuthLayout>
  ),
};
