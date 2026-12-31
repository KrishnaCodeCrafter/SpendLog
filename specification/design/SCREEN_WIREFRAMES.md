# T02 — Screen wireframes and navigation

**Review scope:** all 47 screen IDs from plan.md. Highest-fidelity prototype routes: core entry/history/analytics plus accounts, budgets and appearance. Secondary routes are structural wireframes with navigation only, not actual device actions or working CRUD.

## Navigation contract

Home, History, Add, Analytics, Budgets form the five primary positions. Add launches quick entry (not a permanent tab). Top-level settings accessed from Home. Account/category pickers and detail routes preserve draft and back state in the production app. The global app lock protects every entry point.

## Screen inventory and layout

Ordering within each hierarchy is top-to-bottom; at large fonts stack columns vertically and enable scrolling. Screen-level notes supplement, never replace, the authoritative functional requirements.

### S01 — First launch

**Purpose:** Offline setup, initial account.
**Prototype fidelity:** Structural wireframe; actions route to related screens only.
**Visual hierarchy:**
- Welcome to SpendLog
- Create first account
- Currency: INR
- Theme: system

**Related routes:** Continue → S03; Create account → S17.

**States / acceptance:** Skip optional data, validate initial account/currency; no signup or online onboarding.

### S02 — App lock

**Purpose:** Device authentication gate.
**Prototype fidelity:** Structural wireframe; actions route to related screens only.
**Visual hierarchy:**
- Locked balance preview
- Use system biometric or device credential
- Fallback and retry

**Related routes:** Unlock demo → S03; Privacy settings → S38.

**States / acceptance:** Locked, retry, credential failure, device credential unavailable; no ledger content behind the prompt.

### S03 — Home

**Purpose:** Period overview, quick entry and drill-down.
**Prototype fidelity:** Interactive or higher-fidelity review screen.
**Visual hierarchy:**
- Spending hero
- Daily average
- Recent transactions
- Account snapshot

**States / acceptance:** No-data and retry states; hero gross/refund/net, daily average denominator, recent activity. Review: Add, drill account and analytics.

### S04 — Quick entry

**Purpose:** Expense, income, transfer with calculator.
**Prototype fidelity:** Interactive or higher-fidelity review screen.
**Visual hierarchy:**
- Amount and expression
- Account and category
- Description
- Save

**States / acceptance:** Empty amount disables Save; positive calculation, invalid expression, same account transfer, missing rate error, draft/cancel and idempotent save. Calculator entry is the hero.

### S05 — Extended entry

**Purpose:** Additional transaction fields.
**Prototype fidelity:** Interactive or higher-fidelity review screen.
**Visual hierarchy:**
- Date/time
- Merchant and payment method
- Tags and notes
- Receipt and template

**Related routes:** Receipt → S29; Templates → S35; Back to entry → S04.

**States / acceptance:** Date defaults now, validation for future dates, optional fields and receipt. Return preserves draft.

### S06 — Account picker

**Purpose:** Select active accounts; native balances.
**Prototype fidelity:** Interactive or higher-fidelity review screen.
**Visual hierarchy:**
- Selected account
- Cash, bank, card
- Archive excluded

**States / acceptance:** Native-currency and signed balances; no active account directs create; archived unavailable.

### S07 — Category picker

**Purpose:** Choose valid income or expense category.
**Prototype fidelity:** Interactive or higher-fidelity review screen.
**Visual hierarchy:**
- Search categories
- Parent and subcategory
- Create a category

**States / acceptance:** Empty search and quick create; income and expense kinds cannot mix.

### S08 — Transfer details

**Purpose:** Two accounts, currency conversion, explicit fee.
**Prototype fidelity:** Structural wireframe; actions route to related screens only.
**Visual hierarchy:**
- Source account
- Destination account
- Debit/credit amount
- FX rate
- Separate fee review

**Related routes:** Manual FX rate → S09; Back to entry → S04.

**States / acceptance:** Same account invalid; show explicit debit/credit rate and optional fee as separate ordinary expense.

### S09 — Rate editor

**Purpose:** Explicit historical manual conversion.
**Prototype fidelity:** Structural wireframe; actions route to related screens only.
**Visual hierarchy:**
- Currency code
- Effective date
- INR per unit
- Converted preview

**Related routes:** Return to transfer → S08; Currency preferences → S39.

**States / acceptance:** Missing, stale, nonpositive rate error, user confirmation, no retroactive updates.

### S10 — History

**Purpose:** Grouped transactions and searches.
**Prototype fidelity:** Interactive or higher-fidelity review screen.
**Visual hierarchy:**
- Search & filter
- Daily totals
- Transaction list

**States / acceptance:** No results vs empty ledger; no transfer expenses in daily net; filters and group totals; clear selection.

### S11 — Filters and sort

**Purpose:** Combinable ledger filters.
**Prototype fidelity:** Interactive or higher-fidelity review screen.
**Visual hierarchy:**
- Date range
- Account and category
- Type
- Merchant, tags, method
- Amount range

**States / acceptance:** Date and amount range errors; clear/apply; restore selected filters.

### S12 — Transaction detail

**Purpose:** Native and INR amounts, linked records.
**Prototype fidelity:** Interactive or higher-fidelity review screen.
**Visual hierarchy:**
- Amount and type
- Account, category, date
- Description and rate snapshot
- Related expenses

**States / acceptance:** Linked refund/transfer/fee, source rate, receipt error; duplicate, edit revision conflict, delete confirmation.

### S13 — Refund / adjustment

**Purpose:** Refund against original or adjustment with reason.
**Prototype fidelity:** Structural wireframe; actions route to related screens only.
**Visual hierarchy:**
- Original expense
- Remaining refundable amount
- Receiving account
- Reason

**Related routes:** Return to detail → S12.

**States / acceptance:** Remaining refund, native amounts, linked original; adjustment requires reason; validate prior amount.

### S14 — Recently deleted

**Purpose:** Recovery and purge, dependencies.
**Prototype fidelity:** Interactive or higher-fidelity review screen.
**Visual hierarchy:**
- Deleted transaction list
- Restore preview
- Permanent deletion confirmation

**States / acceptance:** Empty trash; restore dependencies and purge warning; no silent loss.

### S15 — Accounts

**Purpose:** Assets and liabilities, net worth.
**Prototype fidelity:** Interactive or higher-fidelity review screen.
**Visual hierarchy:**
- Net worth
- Account balance cards
- Create account

**States / acceptance:** Net worth native/INR as of rate date, partial valuation when missing rate, signed credit liability.

### S16 — Account detail

**Purpose:** Movement list and balance.
**Prototype fidelity:** Interactive or higher-fidelity review screen.
**Visual hierarchy:**
- Signed balance
- Credit limit if card
- Recent movements
- Reconcile, archive

**States / acceptance:** Movements separate from spending; card outstanding and limit when configured; archive retains history.

### S17 — Create/edit account

**Purpose:** Type, currency and opening balance.
**Prototype fidelity:** Structural wireframe; actions route to related screens only.
**Visual hierarchy:**
- Account name
- Kind and currency
- Opening balance and date
- Icon and colour

**Related routes:** Accounts → S15.

**States / acceptance:** Opening date/balance validation; currency immutable after activity; archive referenced account.

### S18 — Analytics

**Purpose:** Weekly/monthly/yearly trends and totals.
**Prototype fidelity:** Interactive or higher-fidelity review screen.
**Visual hierarchy:**
- Period
- Gross, refund and net
- Spending trend
- Category breakdown

**States / acceptance:** Partial periods and zero-denominator, gross/refund/net clear, chart/table and period filter drill-down.

### S19 — Category analysis

**Purpose:** Gross category shares; net/refunds.
**Prototype fidelity:** Interactive or higher-fidelity review screen.
**Visual hierarchy:**
- Donut and accessible data list
- Parent/subcategory drill-through

**States / acceptance:** Gross-only donut; refund/net separately; no gross data; hierarchy includes descendants once.

### S20 — Daily averages

**Purpose:** Calendar-day, active-day, rolling averages.
**Prototype fidelity:** Interactive or higher-fidelity review screen.
**Visual hierarchy:**
- Net daily / elapsed days
- Gross daily
- Active-day average
- Rolling averages

**States / acceptance:** Calendar-day denominator incl zero spend; active-day avg gross only; rolling dates; unavailable if no elapsed days.

### S21 — Spending calendar

**Purpose:** Daily heatmap and drill-down.
**Prototype fidelity:** Interactive or higher-fidelity review screen.
**Visual hierarchy:**
- Month grid
- Daily totals
- No-spend count

**States / acceptance:** Calendar labels for each day; no-spend definition, drill filtered history; 48dp targets or list fallback.

### S22 — Detailed insights

**Purpose:** Spending patterns and breakdowns.
**Prototype fidelity:** Structural wireframe; actions route to related screens only.
**Visual hierarchy:**
- Weekday / weekend
- Top merchants
- Payment methods
- Tag overlaps
- Fixed / variable

**Related routes:** History → S10.

**States / acceptance:** Comparison uncertainty, insufficient data, multi-tag overlap, explicit metric units.

### S23 — Budgets

**Purpose:** Overall and category limits.
**Prototype fidelity:** Interactive or higher-fidelity review screen.
**Visual hierarchy:**
- Overall progress
- Category budgets
- Create budget

**States / acceptance:** Warning/overrun text, negative net refund separated; no budgets create CTA.

### S24 — Budget editor

**Purpose:** Scope, period, limit, warning threshold.
**Prototype fidelity:** Structural wireframe; actions route to related screens only.
**Visual hierarchy:**
- Overall or category
- Weekly, monthly, yearly or custom
- Limit (INR)
- Warning threshold

**Related routes:** Budget overview → S23.

**States / acceptance:** Scope/overlap/date/amount checks, historical edit confirmation.

### S25 — Budget detail

**Purpose:** Usage, remaining, period history.
**Prototype fidelity:** Structural wireframe; actions route to related screens only.
**Visual hierarchy:**
- Current cycle
- Contributing transactions
- Prior cycles

**Related routes:** History → S10; Edit budget → S24.

**States / acceptance:** Net used and remaining, prior cycles, contributing expense/refund drill.

### S26 — Recurring list

**Purpose:** Upcoming and pending expenses.
**Prototype fidelity:** Structural wireframe; actions route to related screens only.
**Visual hierarchy:**
- Upcoming recurring rules
- Paused rules
- Due review

**Related routes:** Create recurrence → S27; Occurrence detail → S28.

**States / acceptance:** Upcoming vs pending vs paused; no recurring rules CTA.

### S27 — Recurrence editor

**Purpose:** Schedule and template controls.
**Prototype fidelity:** Structural wireframe; actions route to related screens only.
**Visual hierarchy:**
- Expense/income/transfer template
- Interval, anchor date
- End date
- Manual/automatic

**Related routes:** Recurring list → S26.

**States / acceptance:** Monthly anchor/clamp example, interval constraints, manual by default; validation of archived/FX.

### S28 — Recurrence detail

**Purpose:** Confirm, skip or pause occurrence.
**Prototype fidelity:** Structural wireframe; actions route to related screens only.
**Visual hierarchy:**
- Rule details
- Occurrence timeline
- Pending validation

**Related routes:** Edit recurrence → S27; Back to list → S26.

**States / acceptance:** Occurrence unique with pending/posted/skipped; review missing rate/archived item.

### S29 — Receipt capture

**Purpose:** Camera/local file with crop preview.
**Prototype fidelity:** Structural wireframe; actions route to related screens only.
**Visual hierarchy:**
- Local camera or photo picker
- Crop, rotate and retake
- Offline processing notice

**Related routes:** Review text → S30; Cancel → S05.

**States / acceptance:** Permission denied, camera absent, unreadable file, retry or manual entry; no runtime downloads.

### S30 — OCR review

**Purpose:** User verifies suggested fields.
**Prototype fidelity:** Structural wireframe; actions route to related screens only.
**Visual hierarchy:**
- Candidate merchant
- Candidate date
- Candidate total
- Raw recognized text

**Related routes:** Return to entry → S05; View receipt → S31.

**States / acceptance:** Confidence/ambiguity; user confirms total/merchant/date; OCR text is advisory only.

### S31 — Receipt viewer

**Purpose:** Local preview and remove.
**Prototype fidelity:** Structural wireframe; actions route to related screens only.
**Visual hierarchy:**
- Receipt image placeholder
- Zoom and rotate
- Remove confirmation

**Related routes:** Back to detail → S12.

**States / acceptance:** Missing/corrupt attachment, remove confirmation, private file viewer.

### S32 — Category manager

**Purpose:** Manage expense/income hierarchy.
**Prototype fidelity:** Structural wireframe; actions route to related screens only.
**Visual hierarchy:**
- Expense/income tabs
- Category list
- Reorder, archive, merge preview

**Related routes:** Create category → S33.

**States / acceptance:** Archive/merge impact preview, no referenced-category deletion, hierarchy validation.

### S33 — Category editor

**Purpose:** Hierarchy, name, icon, color.
**Prototype fidelity:** Structural wireframe; actions route to related screens only.
**Visual hierarchy:**
- Category kind
- Parent selection
- Name
- Icon & color

**Related routes:** Category manager → S32.

**States / acceptance:** Required unique name, same-kind parent and no cycle, expense nature optional.

### S34 — Merchants / tags / methods

**Purpose:** Manage labels and archive safely.
**Prototype fidelity:** Structural wireframe; actions route to related screens only.
**Visual hierarchy:**
- Merchant list
- Tags
- Payment methods
- Archive and rename

**Related routes:** Settings → S36.

**States / acceptance:** Empty label lists, archived labels retained in history, duplicate-name validation.

### S35 — Templates

**Purpose:** Reuse frequent transactions.
**Prototype fidelity:** Structural wireframe; actions route to related screens only.
**Visual hierarchy:**
- Favorite entries
- Template details
- Duplicate/edit

**Related routes:** Use a template → S04.

**States / acceptance:** No templates create CTA; archived references require correction on use.

### S36 — Settings

**Purpose:** Preferences, privacy and data tools.
**Prototype fidelity:** Interactive or higher-fidelity review screen.
**Visual hierarchy:**
- Appearance and currency
- Security and data
- Reminders and about

**States / acceptance:** Direct routes grouped by preferences, security, data, management; no account/login.

### S37 — Appearance

**Purpose:** Dark, light, system, accent and motion.
**Prototype fidelity:** Interactive or higher-fidelity review screen.
**Visual hierarchy:**
- Theme
- Accent
- Reduced motion
- Haptics

**States / acceptance:** Theme light/AMOLED/system and reduced motion; contrast test selected accent.

### S38 — Privacy and security

**Purpose:** Optional device lock and masking.
**Prototype fidelity:** Structural wireframe; actions route to related screens only.
**Visual hierarchy:**
- Enable device authentication
- Timeout
- Screenshot protection
- Mask notifications/widgets

**Related routes:** Lock preview → S02.

**States / acceptance:** Device credential unsupported, retry, lock timeout and masked state; no custom account login.

### S39 — Currency and preferences

**Purpose:** INR base, additional currencies, date and week.
**Prototype fidelity:** Structural wireframe; actions route to related screens only.
**Visual hierarchy:**
- Currency availability
- Manual rates
- Week starts Monday
- Reporting timezone

**Related routes:** Manual exchange rates → S09.

**States / acceptance:** INR fixed base, manually set currencies/rates; date and week changes explained.

### S40 — Backup and export

**Purpose:** Local backup, restore, reports.
**Prototype fidelity:** Structural wireframe; actions route to related screens only.
**Visual hierarchy:**
- Last success
- Encrypted backup
- Restore
- CSV import
- CSV/PDF export

**Related routes:** Create backup → S41; Restore → S42; CSV import → S43; Build report → S44.

**States / acceptance:** No backup yet, failed/last verified timestamp; local storage picker and plaintext export warning.

### S41 — Create backup

**Purpose:** Encrypted export, password confirmation.
**Prototype fidelity:** Structural wireframe; actions route to related screens only.
**Visual hierarchy:**
- Password and confirm
- Include receipts
- Choose local destination
- Progress and result

**Related routes:** Return to backup hub → S40.

**States / acceptance:** Password confirmation, storage full, canceled, failure no partial success, progress.

### S42 — Restore review

**Purpose:** Validate and replace only after preview.
**Prototype fidelity:** Structural wireframe; actions route to related screens only.
**Visual hierarchy:**
- Select encrypted backup
- Password
- Counts, version and timestamp
- Replace confirmation

**Related routes:** Return to backup hub → S40.

**States / acceptance:** Wrong password/corruption/version mismatch; preview counts and replace-all confirmation, safe rollback.

### S43 — CSV import

**Purpose:** Mapping, duplicates and confirmation.
**Prototype fidelity:** Structural wireframe; actions route to related screens only.
**Visual hierarchy:**
- Select local CSV
- Map columns/accounts
- Validate and preview
- Duplicate warnings

**Related routes:** Return to backup hub → S40.

**States / acceptance:** Malformed row, duplicates, mapping, partial row preview, atomic accepted import.

### S44 — Report builder

**Purpose:** Filtered PDF/CSV output.
**Prototype fidelity:** Structural wireframe; actions route to related screens only.
**Visual hierarchy:**
- Date range
- Account/category/type filters
- Summary, totals and average days
- Export format

**Related routes:** Analytics → S18; Backup hub → S40.

**States / acceptance:** No matching results, range/filter preview, page count, totals and daily denominator.

### S45 — Reminders

**Purpose:** Local reminder settings.
**Prototype fidelity:** Structural wireframe; actions route to related screens only.
**Visual hierarchy:**
- Log expenses
- Backup reminders
- Budget alerts
- Recurring due reminders

**Related routes:** Settings → S36.

**States / acceptance:** Notification permission denial; local reminders only; private text and dedup.

### S46 — Data reset and about

**Purpose:** Privacy, licenses and confirmed deletion.
**Prototype fidelity:** Structural wireframe; actions route to related screens only.
**Visual hierarchy:**
- Application version
- Third-party notices
- Privacy statement
- Reset with confirmation

**Related routes:** Settings → S36.

**States / acceptance:** Data wipe requires explicit confirmation; separately exported files persist; licenses and version.

### S47 — Widget / shortcut

**Purpose:** Masked daily spend and gated add action.
**Prototype fidelity:** Structural wireframe; actions route to related screens only.
**Visual hierarchy:**
- Masked total
- Quick add
- Lock if enabled

**Related routes:** Quick entry → S04; App lock → S02.

**States / acceptance:** Masked widget/shortcut, lock gate before opening quick entry; no financial value by default.

## Review limitations

These routes establish a complete layout inventory and click path, not complete application features. Actual screen layout, touch target, large font, accessibility, storage, OCR and security acceptance remains part of native implementation. Prototype calculations use synthetic fixture records in memory only.
