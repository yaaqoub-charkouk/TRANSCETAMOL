import { Link } from "react-router";
import { SiX, SiFacebook, SiInstagram } from "@icons-pack/react-simple-icons";
import logoImg from "../../assets/svg/logo.svg";
import Button from "../ui/Button";

export default function Footer() {
  const handleSubmit = () => {
    // TODO: Implement newsletter submission functionality.
  };
  const socialLinks = [
    { icon: SiX, name: "X (Twitter)", href: "https://x.com" },
    { icon: SiFacebook, name: "Facebook", href: "https://facebook.com" },
    { icon: SiInstagram, name: "Instagram", href: "https://instagram.com" },
  ];

  return (
    <footer id="contact" className="w-full border-t-2 border-gray-100 bg-white">
      <div className="mx-auto max-w-7xl border-b border-gray-100 bg-white px-6 py-16 lg:px-8 lg:py-24">
        <div className="grid grid-cols-1 gap-12 md:grid-cols-2 lg:grid-cols-4 lg:gap-8">
          <div className="flex flex-col items-start gap-4">
            <Link to="/">
              <img
                src={logoImg}
                alt="Transcetamol Homepage"
                className="h-10 w-auto"
              />
            </Link>
            <p className="text-ink/70 text-sm leading-relaxed">
              Making quality healthcare accessible, affordable, and personal for
              everyone through the power of AI.
            </p>
          </div>
          <div>
            <h3 className="font-heading text-ink font-bold">Platform</h3>
            <ul className="mt-6 space-y-4">
              {["Features", "Roles", "Community"].map((item) => (
                <li key={item}>
                  <Link
                    to={`/#${item.toLowerCase()}`}
                    className="text-ink/70 hover:text-primary text-sm transition-colors"
                  >
                    {item}
                  </Link>
                </li>
              ))}
            </ul>
          </div>
          <div>
            <h3 className="font-heading text-ink font-bold">Company</h3>
            <ul className="mt-6 space-y-4">
              {["About Us", "Blog", "Press", "Contact"].map((item) => (
                <li key={item}>
                  <Link
                    to={`/${item.replace(" ", "-").toLowerCase()}`}
                    className="text-ink/70 hover:text-primary text-sm transition-colors"
                  >
                    {item}
                  </Link>
                </li>
              ))}
            </ul>
          </div>
          <div className="space-y-4">
            <h3 className="font-heading text-ink font-bold">Stay updated</h3>
            <p className="text-ink/70 text-sm leading-relaxed">
              Subscribe to our newsletter for the latest updates.
            </p>
            <form
              className="flex w-full items-center"
              onSubmit={(e) => {
                e.preventDefault();
                handleSubmit();
              }}
            >
              <div className="relative w-full">
                <input
                  type="email"
                  id="newsletter"
                  placeholder=" "
                  className="peer border-border hover:border-primary focus:border-primary bg-canvas text-ink w-full rounded-l-xl rounded-r-none border border-r-0 px-4 py-3 text-sm outline-none"
                />
                <label
                  htmlFor="newsletter"
                  className="bg-canvas text-ink/60 peer-focus:text-primary pointer-events-none absolute top-1/2 left-3 -translate-y-1/2 px-1 text-sm transition-all peer-not-placeholder-shown:-top-2.5 peer-not-placeholder-shown:translate-y-0 peer-not-placeholder-shown:bg-white peer-not-placeholder-shown:text-xs peer-focus:-top-2.5 peer-focus:translate-y-0 peer-focus:bg-white peer-focus:text-xs peer-focus:font-medium"
                >
                  Email address
                </label>
              </div>
              <Button
                variant="primary"
                type="submit"
                size="md"
                className="shrink-0 rounded-l-none rounded-r-xl"
              >
                Subscribe
              </Button>
            </form>
            <div className="flex items-center gap-4 pt-4">
              {socialLinks.map(({ icon: Icon, name, href }) => (
                <a
                  key={name}
                  href={href}
                  target="_blank"
                  rel="noopener noreferrer"
                  aria-label={name}
                  className="bg-canvas text-ink/70 hover:text-ink flex h-10 w-10 items-center justify-center rounded-full transition-colors hover:bg-gray-200"
                >
                  <Icon className="h-4 w-4" />
                </a>
              ))}
            </div>
          </div>
        </div>
      </div>
      <div className="mx-auto flex max-w-7xl flex-col items-center justify-between gap-6 px-6 py-8 lg:flex-row lg:px-8">
        <div className="text-ink/70 flex flex-wrap items-center justify-center gap-x-6 gap-y-3 text-sm">
          {[
            { label: "Privacy Policy", to: "/privacy-policy" },
            { label: "Terms of Service", to: "/terms-of-service" },
            { label: "Cookie Policy", to: "/privacy-policy#cookies" },
          ].map((item) => (
            <Link
              key={item.to}
              to={item.to}
              className="hover:text-primary transition-colors"
            >
              {item.label}
            </Link>
          ))}
        </div>
        <p className="text-ink/70 text-center text-sm sm:text-right">
          © {new Date().getFullYear()} Transcetamol. All rights reserved.
        </p>
      </div>
    </footer>
  );
}
