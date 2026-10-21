import type { ReactNode } from "react";
import {
  ArrowLeft,
  ArrowUpRight,
  FileText,
  Printer,
  ShieldCheck,
} from "lucide-react";
import { Link } from "react-router";
import PublicNavbar from "../components/navigation/PublicNavbar";
import Footer from "../components/navigation/Footer";

export interface LegalSection {
  id: string;
  title: string;
  content: ReactNode;
}

interface LegalPageLayoutProps {
  kind: "terms" | "privacy";
  description: string;
  summary: string;
  sections: LegalSection[];
}

const documents = [
  {
    kind: "terms",
    title: "Terms of Service",
    path: "/terms-of-service",
    icon: FileText,
  },
  {
    kind: "privacy",
    title: "Privacy Policy",
    path: "/privacy-policy",
    icon: ShieldCheck,
  },
] as const;

export default function LegalPageLayout({
  kind,
  description,
  summary,
  sections,
}: LegalPageLayoutProps) {
  const document = documents.find((item) => item.kind === kind)!;
  const relatedDocument = documents.find((item) => item.kind !== kind)!;
  const Icon = document.icon;

  return (
    <div className="bg-canvas text-ink min-h-screen">
      <title>{`${document.title} | Transcetamol`}</title>
      <meta name="description" content={description} />
      <a
        href="#legal-content"
        className="bg-ink fixed top-4 left-4 z-[60] -translate-y-24 rounded-lg px-4 py-3 text-white focus:translate-y-0 print:hidden"
      >
        Skip to content
      </a>
      <div className="print:hidden">
        <PublicNavbar />
      </div>
      <main id="legal-content" tabIndex={-1} className="outline-none">
        <header className="border-border border-b">
          <div className="mx-auto max-w-7xl px-6 pt-8 lg:px-8 lg:pt-12">
            <Link
              to="/"
              className="text-ink/65 hover:text-ink inline-flex items-center gap-2 rounded text-sm transition-colors focus-visible:outline-2 focus-visible:outline-offset-4 print:hidden"
            >
              <ArrowLeft className="h-4 w-4" aria-hidden="true" />
              Back to home
            </Link>
            <div className="flex items-start justify-between gap-8 py-10 sm:py-12">
              <div className="max-w-3xl">
                <p className="text-status-active-text mb-4 text-xs font-semibold tracking-[0.18em] uppercase">
                  Trust & transparency
                </p>
                <h1 className="text-4xl leading-tight font-bold tracking-tight sm:text-5xl lg:text-6xl">
                  {document.title}
                </h1>
                <p className="text-ink/70 mt-5 max-w-2xl text-base leading-8 sm:text-lg">
                  {description}
                </p>
                <div className="text-ink/65 mt-6 flex flex-wrap items-center gap-x-4 gap-y-3 text-xs sm:text-sm">
                  <span>
                    Last updated{" "}
                    <time dateTime="2026-09-26">September 26, 2026</time>
                  </span>
                  <span className="border-border rounded-full border bg-white px-3 py-1 font-medium">
                    Version 1.0
                  </span>
                </div>
              </div>
              <div
                className="bg-primary/10 hidden rounded-3xl p-7 sm:block"
                aria-hidden="true"
              >
                <Icon
                  className="text-status-active-text h-12 w-12"
                  strokeWidth={1.5}
                />
              </div>
            </div>
            <nav
              aria-label="Legal documents"
              className="-mb-px flex gap-6 sm:gap-8 print:hidden"
            >
              {documents.map((item) => (
                <Link
                  key={item.kind}
                  to={item.path}
                  aria-current={item.kind === kind ? "page" : undefined}
                  className={`inline-flex items-center gap-2 border-b-2 py-4 text-sm font-semibold transition-colors focus-visible:outline-2 focus-visible:outline-offset-4 ${item.kind === kind ? "border-primary text-status-active-text" : "text-ink/60 hover:text-ink border-transparent"}`}
                >
                  <item.icon className="h-4 w-4" aria-hidden="true" />
                  {item.title}
                </Link>
              ))}
            </nav>
          </div>
        </header>

        <div className="mx-auto grid max-w-7xl gap-8 px-6 py-10 lg:grid-cols-[240px_minmax(0,1fr)] lg:gap-14 lg:px-8 lg:py-14 print:block">
          <aside className="print:hidden">
            <div className="lg:sticky lg:top-28">
              <nav
                aria-label="On this page"
                className="border-border rounded-2xl border bg-white p-5"
              >
                <h2 className="mb-4 text-sm font-bold">On this page</h2>
                <ol className="grid gap-1 sm:grid-cols-2 lg:grid-cols-1">
                  {sections.map((section, index) => (
                    <li key={section.id}>
                      <Link
                        to={`${document.path}#${section.id}`}
                        className="text-ink/65 hover:bg-canvas hover:text-status-active-text flex items-baseline gap-3 rounded-lg px-2 py-2 text-sm leading-5 transition-colors focus-visible:outline-2 focus-visible:outline-offset-2"
                      >
                        <span
                          className="text-ink/40 shrink-0 text-xs tabular-nums"
                          aria-hidden="true"
                        >
                          {String(index + 1).padStart(2, "0")}
                        </span>
                        {section.title}
                      </Link>
                    </li>
                  ))}
                </ol>
              </nav>
              <button
                type="button"
                onClick={() => window.print()}
                className="text-ink/65 hover:text-ink mt-5 inline-flex items-center gap-2 rounded px-2 py-2 text-sm transition-colors focus-visible:outline-2 focus-visible:outline-offset-2"
              >
                <Printer className="h-4 w-4" aria-hidden="true" />
                Print this page
              </button>
            </div>
          </aside>

          <div className="min-w-0 space-y-6">
            <div className="border-primary/20 bg-primary/5 rounded-2xl border p-6 sm:p-8">
              <h2 className="text-lg font-bold">Before you read</h2>
              <p className="text-ink/75 mt-3 text-sm leading-7 sm:text-base">
                {summary}
              </p>
              <p className="text-ink/60 mt-4 text-sm leading-6">
                Transcetamol is a healthcare management platform. The
                information presented on this site is for general informational
                purposes and does not constitute professional medical advice.
              </p>
            </div>

            <article
              aria-label={document.title}
              className="border-border divide-border divide-y rounded-2xl border bg-white px-6 sm:px-9 print:border-0 print:px-0"
            >
              {sections.map((section, index) => (
                <section
                  key={section.id}
                  id={section.id}
                  aria-labelledby={`${section.id}-title`}
                  className="scroll-mt-28 py-8 sm:py-9"
                >
                  <h2
                    id={`${section.id}-title`}
                    className="flex items-baseline gap-3 text-xl font-bold sm:text-2xl"
                  >
                    <span
                      className="text-status-active-text text-sm font-medium tabular-nums"
                      aria-hidden="true"
                    >
                      {String(index + 1).padStart(2, "0")}
                    </span>
                    {section.title}
                  </h2>
                  <div className="text-ink/75 [&_a]:text-status-active-text [&_strong]:text-ink mt-4 space-y-4 text-sm leading-7 sm:text-base sm:leading-8 [&_a]:underline [&_a]:underline-offset-4 [&_li]:ps-1 [&_strong]:font-semibold [&_ul]:list-disc [&_ul]:space-y-2 [&_ul]:ps-5">
                    {section.content}
                  </div>
                </section>
              ))}
            </article>

            <Link
              to={relatedDocument.path}
              className="group border-border hover:border-primary flex items-center justify-between gap-4 rounded-2xl border bg-white p-6 transition-colors focus-visible:outline-2 focus-visible:outline-offset-4 print:hidden"
            >
              <span>
                <span className="text-ink/60 mb-1 block text-xs">
                  Continue reading
                </span>
                <span className="font-heading text-lg font-bold">
                  {relatedDocument.title}
                </span>
              </span>
              <ArrowUpRight
                className="text-status-active-text h-5 w-5 shrink-0"
                aria-hidden="true"
              />
            </Link>
          </div>
        </div>
      </main>
      <div className="print:hidden">
        <Footer />
      </div>
    </div>
  );
}
