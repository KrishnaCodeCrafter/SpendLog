# T02 — Midnight Ledger design system
**Status:** Design candidate for user review. **Source:** ../../plan.md revision 1.2.
No functional Android app implementation, model downloads, or new Gradle dependencies in T02.

## Product character
Quiet, precise, expressive. A high-contrast ledger with an emerald primary action, large tabular totals, restrained progress and chart colors, and one dominant question per screen. The home hero answers “how much did I spend?”; category and account details remain a tap away. No decorative photos, filler banners, remote assets, promotional copy, or cloned financial-app interface.

## Design tokens (Compose implementation contract)
Use Kotlin named tokens in T03; hex values here are source-of-truth design proposals. Dynamic system colors are optional preference, disabled by default to preserve identity. The theme offers AMOLED dark and light; system selection in settings.

| Token | AMOLED dark | Light | Usage |
|---|---|---|---|
| background | #08090C | #F6F7FA | Edge-to-edge page |
| surface | #14161C | #FFFFFF | Grouped financial content |
| surfaceRaised | #1D2028 | #EEF1F6 | Inputs, selected groups |
| outline | #303640 | #D5D9E0 | Separators and boundaries |
| onBackground / onSurface | #F5F7FA | #141922 | Primary text / totals |
| onSurfaceVariant | #A8AFBE | #596273 | Secondary text and units |
| primary | #35D99A | #087A50 | Primary action/income |
| onPrimary | #071D14 | #FFFFFF | Primary button label |
| primaryContainer | #102D24 | #E2F5EC | Selected chips / hero |
| accentSecondary | #A78BFA | #7044B9 | Supplemental chart |
| warning | #F7B955 | #945000 | Approaching limit |
| error | #FF667A | #AA2541 | Error/expense/overrun |
| info / transfer | #8CBFFF | #1B5DB3 | Transfer/neutral info |
| divider | #27303B | #DCE2E9 | Group separators |

Color is never the only status: expense minus sign/type, income plus sign/type, transfer directional arrow/type; overrun explicitly labeled. Category colors are supplementary swatch accents, not standalone text on light backgrounds. Chart legends and labelled lists are required; negative net categories are shown as signed bars or list values, not negative pie wedges. User accent override must preserve contrast.

### Preliminary contrast calculation (WCAG relative luminance)
| Foreground/background pair | Dark | Light |
|---|---:|---:|
| Primary text vs page | 18.55:1 | 16.45:1 |
| Secondary text vs surface | 8.22:1 | 6.14:1 |
| Primary vs primaryContainer | 8.11:1 | 4.73:1 |
| Error vs surface | 6.40:1 | 6.88:1 |
| Button label vs primary | 9.66:1 | 5.37:1 |
All sampled text pairs exceed 4.5:1. This is not a complete WCAG or Android accessibility audit; verify actual font, compositing, focus indicators, disabled states, category swatches, and TalkBack in T03/T15.

### Type scale
System Roboto / platform sans-serif, no online fonts. Numbers use tabular figures and signed currency. Locale-formatted amount, accessible spoken currency labels, native currency + INR valuation where applicable. Do not shrink amount text below readable minimum; wrap or adapt component.

| Role | Size / line height (sp) | Weight |
|---|---|---|
| Hero amount | 38 / 44 | Bold 700–800 |
| Amount entry | 36 / 42 | Bold |
| Page heading | 22 / 28 | Semibold |
| Section title | 16 / 22 | Semibold |
| Body / amount row | 14–16 / 20–24 | Regular / Medium |
| Caption / support | 12–13 / 18 | Medium |
| Keypad digit | 20 / 26 | Semibold |

### Geometry and motion
- Layout spacing: 4, 8, 12, 16, 20, 24, 32dp; compact mobile side padding 16–20dp; expanded adaptive two-pane when useful, never force phone widths.
- Radius: keys/inputs 12–14dp; chips 12dp; grouped surface 18–20dp; financial hero 24dp; central add 16–18dp.
- Minimum interactive hit target 48x48dp in production Compose, including chart drill-down, calendar cells, icon actions and bottom navigation. Use 48dp semantic/minimum size even when drawn icon smaller. Compact preview visual targets are illustrative; native hit areas must be tested.
- Navigation bars and content apply status/navigation/IME insets. Bottom Add reachable; on small phones amount entry scrolls, save sticky above navigation; keyboard must not overlap content.
- Motion 150–250ms state, 250–400ms chart transitions, honour system animator duration and reduced motion. No mandatory animated count-up. Optional haptic on valid keypad actions/save; respect settings.
- Font scale 1.0–2.0. Allow wrapping; one-column metrics at large scale; no fixed-height text cells. For narrow widths/large text use scroll, list fallback for charts, content descriptions and accessible navigation labels.
- Money is not encrypted by UI masking; privacy hide controls are independent of database protection and lock.

## Components and contracts

| Component | Inputs / visual states | Implementation notes |
|---|---|---|
| AppScaffold | route, title, top action, lock/ready | Edge-to-edge, restore back-stack scroll; secure gate before content, nav only top-level |
| PeriodSelector | Week/Month/Year, previous/next, exact range | Week Monday, elapsed days; secondary custom/date choices in production; disable future |
| FinancialHero | net gross refund currency | Always show gross + refunds near net; never display fabricated data |
| StatPair | label, value, denominator / unit | Wrap/stack at 200%; show unavailable rather than divide by zero |
| SignedTransactionRow | kind, account(s), amount, category, date, archived | Explicit direction/sign and transaction type; semantic full row click |
| Keypad | expression, calculator/result, invalid | Digits, decimal, four arithmetic ops, clear/backspace, confirm; no arbitrary eval; production BigDecimal, checked integer minor units |
| QuickEntryForm | type, account, category, date, description, optional fields | Recent category shortcuts + full picker; account labels distinct from payment method; Transfer omits category, distinct accounts, FX and separate optional fee |
| CategoryChip | name, icon, supplemental color, selected, archived | Active unique accessible label, archive badges; archived not selectable for new postings |
| AccountPicker | accounts native balances/currency | Card liability negative, signed balance, disabled archived rows |
| TrendChart / Donut | time bins, values, category gross | Accessible data list, labeled period/units/drill, show empty, gross donut only |
| BudgetProgress | net, limit, warning, period | Clamp progress drawing, show actual percentage/remaining/overrun text; not summed overlapping scopes |
| CalendarHeatmap | date and spending | Mark gross expense days, explicit labels, 48dp tap target, text/list fallback for large font |
| Notice / InlineError | result, retry/undo, cause | Screen reader live region; retain draft on validation and errors; no color-only cues |
| EmptyState | explanation + primary action | One meaningful button; distinguish no data from filtered/no results |
| ConfirmationSheet | destructive action & impact | Clear primary and cancel, affected links/records, explicit purge/replace/wipe |
| SecureGate | lock state, retry, credential fallback | Never expose financial content in recent apps/widget/notification if masked; use native credential prompt, not mock PIN |

## Primary flows (T02 review)
1. First launch → create first account / skip optional details → Home (no login).
2. Home Add → Expense → type expression 200+50, pick Food/account, optional note → save → History shows new record → Analytics updates net expense by ₹250 → Daily averages shows net/31 days in December reference dataset. Undo/error/duplicate protection specified in production. No permanent preview data.
3. Change entry tab to Income: category list changes, income + amount without inflating expenses. Transfer: source/destination, no category, distinct validation; transfers don't change net spending. Foreign FX/fee paths shown as screen wireframes.
4. History → type/filter → detail → related receipt/refund/delete → recently deleted → restore; return to history with filters. Prototype supports basic deletion/restore, not production linked/dependency safeguards.
5. Analytics → period selector → category gross donut → filtered history, chart period and calendar date drill; daily average includes zero-spend days, transfer does not contribute.
6. Budget overview → category budget detail/editor; budget calculation in demo uses current period net. Editor is a wireframe.
7. Settings → Appearance/Privacy/Backup → review states; all security, OCR, file, import/export, OS prompt actions are structural wireframes only.

## State rules
- Loading: skeleton only for measurable asynchronous work; no sample totals shown as user data.
- Empty: first expense or relevant create action; no chart if no data; zero net is a valid amount, not missing data.
- Error: clear cause, retry if possible, don't discard draft; validation anchored to field; no partial ledger writes.
- Permission denied: allow manual receipt/entry, notifications optional; no remote workaround.
- Offline: normal operation, not an error/banner. User-selected cloud file provider may be unavailable, show local picker guidance.
- Destructive: confirm impact, atomic action, restore/undo when possible; no permanent wipe without explicit acknowledgment.
- Archived: readable in history, disabled for new postings unless allowed by domain rule.
- Lock: require system credential for protected routes; masked dashboard/widgets.
- Accessibility: semantic headings, labels, logical focus order, content descriptions, chart table alternative, haptic optional, no unexplained symbols. Check actual native TalkBack and 200% font at implementation.

## Review and acceptance
Open prototype.html in a local browser (no server or network required). Use screen dropdown/navigator, Light mode and 200% text toggles; try the entry→history→analytics flow and return to reset demo. The prototype uses an explicit synthetic reference date, 31 December 2026; it is not a real ledger. The native app will use Kotlin domain calculations with integer/decimal money, dates and encrypted storage; JS prototype arithmetic is a UI demonstration only. The compact quick-entry composition places calculator digits before optional notes; Save uses a separate footer rather than overlaying the scrolling keypad. Parentheses in the production calculator remain optional.

### Verification evidence
- Node smoke suite: eight groups passed (47 route renders, golden ledger, calculator validation, save/history/analytics, income/transfer behavior, category drill/delete/restore, theme/large text/empty/error, no linked network resources or persistence). Run `node specification/design/prototype.test.cjs`.
- Edge headless browser check: 57 assertions passed at a narrow review viewport, including all route horizontal fit, calculator button interaction, live totals, daily average, shell fit and separate Save footer. Re-run using `./specification/design/browser-qa.ps1` from the project's PowerShell terminal.
- Visually inspected home, quick entry, light analytics and the revised entry screenshot. Fixed narrow review toolbar clipping and Save overlap; final keypad fully visible in inspected compact sample. Nested scrolling remains intentional for optional entry details and longer pages.
- All 47 screen routes are present; 18 higher-fidelity or interactive screens and 29 structural wireframes. Native TalkBack, physical device layouts, accessibility, true date/currency arithmetic, and financial data/security are still pending.

Production design approval required before T03. Check content hierarchy, category palette, keypad speed, clarity of net vs gross, and average daily denominator. After approval carry the agreed visual system into Compose and run device accessibility/layout checks, not copy HTML into Android.
