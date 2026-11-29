# Lingo AI — Android design system (0.3)

Source: UI UX Pro Max SKILL.md, https://github.com/nextlevelbuilder/ui-ux-pro-max-skill (read online; local CLI unavailable). This is a manually authored application of its published guidance, not generated output from its search script.

## Principles
- Learning utility, content-first. Keep persistent navigation outside the player.
- Home: connection state, platform selection, open link, resume current page (session only).
- Player: back, home, refresh, settings, web content, a single clear translate action; stop appears during translation. Preserve WebView when navigating between screens; pause playback outside player.
- Settings: account, model, bilingual subtitles. Confirm sign-out. Prefer remembered available model; if no saved model, select a listed Sol model when available, otherwise require selection.
- Dark palette: background #101820, surface #202B36, raised #23333F, primary #76E5CB, text #F1F5FA, secondary #A9B8C2, border #2A3947.
- Native system typography, Arabic right alignment, directional platform rows, English names kept readable. Buttons 48–56dp where possible; dynamic-height cards; scrollable settings/home; no fixed screen-width layouts. Main text 15–19sp; headings 22–32sp; secondary 13sp.
- Use line icons, visible labels and touch ripple feedback. Announce status text via accessibility live region. System-bar and keyboard insets handled separately. Do not disable zoom or bypass platform authentication.
- Translation states: signed out, loading, ready, reading, translating, stopping, complete, error. Keep existing caching and token sharing behavior; no voice, paid API, or new usage caps.

## Validation still required on a device
Small-screen and large font scaling, TalkBack, native fullscreen player, OAuth and real subtitles on each platform, network failures and return from browser, light system navigation contrast, landscape, debug signing compatibility.

## Translation profile (0.4.0)
- One editable summary card in Home and Settings, compact shortcut in Player.
- Explicit Save / Cancel / Defaults. Free-text target language and optional multiline custom translation instructions. Block changes during an active run; cache by profile.
- Visible version marker on Home to diagnose outdated installations.

### Caption appearance and About (v0.5.0)
- Keep appearance accessible from the player and settings; do not restart a translation to change its display.
- Provide a dark preview, labeled size and vertical-position sliders, top/center/bottom presets, save/cancel/reset. Use the same accent and rounded surfaces as the rest of the app.
- Present developer contact and memorial dedication in a quiet, scrollable About dialog. Preserve the dedication wording; make email actionable without sending anything automatically.

### 0.7.0 glass surfaces
Use diagonal dark blue-green gradients, subtle 1dp borders, mint accents and opaque-enough fields. Keep a labeled settings gear in home and player headers. Use the same vector brand mark in launcher, home and about. Blur is optional OS-supported window blur, not required for contrast. Do not modify the platform web content or translation behavior.
