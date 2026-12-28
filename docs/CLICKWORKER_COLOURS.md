# Clickworker colour reference applied

DEKIMU SCHOLAR does **not** copy Clickworker logos, screenshots, icons, wordmark, app assets, or proprietary UI. Only colour choices are reused.

## Source

Clickworker public homepage CSS variables observed at `https://www.clickworker.com`:

```
--hp-navy: #071f2d
--hp-navy-raised: #10283a
--hp-accent: #ee7620
--hp-accent-dark: #c25e14
--hp-text: #1b2430
--hp-muted: #4a5668
--hp-muted-on-dark: #c9d3e0
--hp-line: #e3e7ed
--hp-soft: #f5f7fa
--hp-radius: 6px
```
Also observed yellow accent `#f8b02f`, `theme-color #ffffff`, GDPR button `#373737`, mask icon `#f8b02f`, and `#ff9800`/`#ed8d00` in CSS. The applied core palette uses `#ee7620` / `#c25e14` / `#f8b02f`.

## Android tokens

```
cw_navy #071F2D
cw_navy_raised #10283A
cw_orange #EE7620
cw_orange_dark #C25E14
cw_yellow #F8B02F
cw_text #1B2430
cw_muted #4A5668
cw_muted_on_dark #C9D3E0
cw_line #E3E7ED
cw_soft #F5F7FA
```

`app/src/main/res/values/colors.xml` maps existing DEKIMU `navy_*`, `gold_*`, `surface_*`, `ink_*`, `line`, `colorPrimary`, `colorSecondary`, etc. to this palette while preserving semantic states.

## Perfect-design rules

- Light app surfaces; no dark full-page Home.
- Deep navy for structure, not everywhere.
- Orange for primary/secondary emphasis, not saturated clutter.
- Yellow sparingly.
- Soft light surfaces; thin `#E3E7ED` dividers.
- Ink `#1B2430`, muted `#4A5668`.
- Normal text contrast target 4.5:1; large text 3:1.
- No colour-only meaning.
- 48dp touch targets; 8dp minimum spacing; 6-12dp radii; generous section padding.
- Subtle scrim only for readable photographic text.
- No Clickworker assets copied.
