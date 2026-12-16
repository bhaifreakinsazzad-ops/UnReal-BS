# UnReal Systems (Android)

Native Android (Kotlin + Jetpack Compose) rewrite of **UnReal Systems** (`bhaifreakinsazzad-ops/UnReal-BS`).

## Features Ported
- **Bilingual EN / বাংলা UI**: Live switcher across Auth, Dashboard, Wallet, AI Hub, Ads, Cards, CRM, and Operator Admin screens with custom bundled `Inter`, `Hind Siliguri`, and `JetBrains Mono` typography.
- **Auth & Founding Pilot Intake**: Email/password sign-in & registration backed by Room + SHA-256 verification, plus the Founding Agency Pilot eligibility application form.
- **Agency Control Room Dashboard**: Wallet balance, CRM connections status, active ad campaigns, quick-action routing, and UnReal AI shortcut.
- **BDT Wallet & AI Packages**: Deposit requests via bKash, Nagad, Rocket, Upay, Bank, or Cash; Starter (৳699 -> ৳720), Growth (৳999 -> ৳1,150), and Pro (৳1,999 -> ৳2,600) AI bundles; and immutable wallet ledger history.
- **Metered AI Subscriptions & Free UnReal AI**: 5 models across OpenAI, Google, and Anthropic priced at `1.45x` markup with 5 free daily `gpt-4o-mini` turns, token usage logging, copy & Android `TextToSpeech` voice playback, and optional live REST calls when API keys are supplied in the Secrets panel.
- **Managed Meta Ads & Virtual Cards**: Ad campaign builder with AI copy helper, exact `15%` setup fee (`৳199` floor, `৳2,999` cap, `৳1,000` minimum spend), wallet setup-fee debit & automatic refund on admin rejection, plus virtual card orders & password-protected one-time credential reveal.
- **Tenant-Isolated CRM & Ecosystem**: Conversations Inbox, Contacts CRUD/tagging, Workflows/Sites/AI Agents/Agent Studio gated by assigned GHL Location ID, Social Market draft composer, 22 categorized Integrations, App Developer WebView IDE + AI code apply, and MeetAlly/Agentic HQ/Opportunities/Credit Center modules.
- **Operator Admin Hub**: Approve/reject deposits, fulfill virtual card orders, manage ad campaign status/metrics, assign tenant GHL Location IDs, inspect AI rates, and review pilot applications.

## Optional API Keys (Secrets Panel)
Add optional keys via the AI Studio Secrets panel (`.env`):
- `OPENAI_API_KEY`
- `ANTHROPIC_API_KEY`
- `GOOGLE_AI_API_KEY`
- `ADMIN_EMAIL` (if omitted, the first registered account on the device is Operator Admin)
