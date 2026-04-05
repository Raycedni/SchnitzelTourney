# Feature Landscape

**Domain:** Tournament bracket management (self-hosted, lightweight)
**Researched:** 2026-04-05
**Overall confidence:** MEDIUM-HIGH

## Table Stakes

Features users expect from any tournament bracket tool. Missing any of these and the product feels broken or toy-like.

| Feature | Why Expected | Complexity | Notes |
|---------|--------------|------------|-------|
| Create/delete tournaments | Fundamental CRUD -- every competitor does this | Low | Name, optional image, date |
| Add/remove participants | Cannot run a tournament without people | Low | Name, picture, nickname per PROJECT.md |
| Single-elimination bracket generation | The most common and universally understood format | Medium | Must handle non-power-of-2 counts with BYE auto-advance |
| Automatic BYE handling | Non-power-of-2 participant counts are the norm, not the exception | Medium | BYEs go to higher-seeded participants, distributed evenly across bracket halves |
| Report match results / select winner | The core interaction loop of running a tournament | Low | Click-to-select winner, score optional |
| Automatic bracket advancement | After reporting a result, winner moves to next round without manual intervention | Low | Tightly coupled to result reporting |
| Visual bracket display | Users expect to see the classic bracket tree, not a table of matches | High | SVG or canvas rendering, responsive, the single hardest UI piece |
| Participant seeding / ordering | Users expect control over who faces whom in round 1 | Medium | Manual drag-and-drop reorder at minimum |
| Tournament status tracking | Users need to know: not started / in progress / complete | Low | State machine: DRAFT -> ACTIVE -> COMPLETE |

## Differentiators

Features that set SchnitzelTourney apart. These are not expected by default but create real value, especially for the project's stated use case of recurring casual/skill-based tournaments.

| Feature | Value Proposition | Complexity | Notes |
|---------|-------------------|------------|-------|
| Multiple seeding strategies (Random, Skill-based, Streak-based) | Unique OOP-extensible system -- most tools only offer random or manual | Medium | Already in PROJECT.md requirements. Strategy pattern with clean interface. This is the killer feature. |
| Skill management system | Lets tournaments be skill-specific (e.g., "Darts", "Foosball") and seed accordingly | Medium | Skill entity with localized name, picture, description per PROJECT.md |
| Cross-tournament player history / records | Track participation, placements, and streaks across tournaments -- enables streak-based seeding | Medium | Required for streak-based strategy to function. Also gives players a sense of progression. |
| Multi-language support (DE/EN + extensible) | Uncommon in self-hosted bracket tools. Good for DACH-region communities. | Medium | Translation key system, not hardcoded strings. Per PROJECT.md. |
| Inline participant creation during assignment | Reduces friction: "Oh, new person showed up? Add them right here." | Low | Searchable dropdown with image preview + inline create. Per PROJECT.md. |
| Skill-per-user ratings | Assign per-skill ratings to users so seeding reflects actual ability | Low | Simple numeric rating per user-skill pair |
| Docker one-command deployment | Self-hosted tools that require complex setup lose users. Docker Compose = one command. | Low | Already planned. This is a genuine differentiator over Challonge/Toornament (SaaS) and even over Bracket (which also supports Docker but has more moving parts). |

## Anti-Features

Features to deliberately NOT build. These add complexity without serving SchnitzelTourney's use case.

| Anti-Feature | Why Avoid | What to Do Instead |
|--------------|-----------|-------------------|
| Double elimination brackets | Doubles the bracket complexity (losers bracket, grand finals reset logic). Not needed for casual tournaments. | Stick with single elimination. Add as a future extension only if validated by users. |
| Round-robin / Swiss formats | Different data model, scheduling algorithm, and UI. Scope explosion. | Single elimination only for v1. The strategy pattern can accommodate format variants later. |
| Real-time WebSocket updates | Over-engineered for the use case (small group, one admin running the bracket). Already out of scope per PROJECT.md. | Simple page refresh or polling. Admin is typically the only person updating results. |
| Embed/widget system | Building embeddable iframes is a distribution feature for platforms like Challonge, not for self-hosted tools. | Provide a shareable public URL for viewing brackets instead. |
| Discord/Twitch integration | Esports platform feature. SchnitzelTourney is for in-person casual tournaments (the name suggests Schnitzel, not Fortnite). | Keep the API RESTful so integrations can be built externally if ever needed. |
| Payment/registration system | Monetization and registration flows add massive complexity (forms, validation, payment gateways). | Participants are added by the admin directly. |
| Print-to-PDF bracket export | Niche feature, complex to get right (pagination, scaling for large brackets). | Browser print (Ctrl+P) on the visual bracket page is good enough. |
| Mobile native app | Web-first per PROJECT.md. Responsive web covers mobile viewing. | Ensure the web UI is responsive, especially the bracket view. |
| Advanced analytics / statistics | Dashboards, win-rate graphs, head-to-head stats -- nice but not core. | Simple records (participation + placement) per PROJECT.md. Analytics can layer on top of this data later. |
| Full auth enforcement in v1 | Premature for a first version of a casual tool. Adds login friction. | Auth scaffolding is correct: prepare the infrastructure, enforce later. |

## Feature Dependencies

```
Skill Management ─────────────> Skill-based Seeding Strategy
                                         │
User Skill Ratings ──────────────────────┘

Cross-tournament Records ────> Streak-based Seeding Strategy
         │
         └──────────────────> Player History View

Tournament CRUD ─────────────> Participant Assignment ────> Bracket Generation
                                                                    │
Seeding Strategies (all) ──────────────────────────────────────────┘
                                                                    │
BYE Handling ──────────────────────────────────────────────────────┘
                                                                    │
                                                              Match Reporting ────> Auto-advance
                                                                                        │
                                                                               Tournament Completion
                                                                                        │
                                                                               Records Written

Translation Key System ──────> All UI Labels (parallel concern, not sequential)
```

## MVP Recommendation

**Prioritize (Phase 1 -- functional tournament):**
1. Tournament CRUD (create, load, delete)
2. User/participant management with pictures and nicknames
3. Participant assignment to tournaments (searchable dropdown, inline creation)
4. Single-elimination bracket generation with random seeding
5. BYE handling for non-power-of-2 counts
6. Match result reporting with auto-advance
7. Visual bracket display (the hardest piece -- budget time here)
8. Tournament state machine (draft/active/complete)

**Prioritize (Phase 2 -- the differentiators):**
1. Skill entity management
2. User-skill ratings
3. Skill-based seeding strategy
4. Cross-tournament records tracking
5. Streak-based seeding strategy
6. Player history view

**Prioritize (Phase 3 -- polish):**
1. Multi-language support (DE/EN)
2. Translation key CRUD in admin
3. Auth scaffolding (login UI/API without enforcement)

**Defer indefinitely:**
- Double elimination, round-robin, Swiss (validate need first)
- Real-time updates (polling is fine)
- Embed/widget system
- Platform integrations

## Complexity Hot Spots

The following features carry disproportionate complexity and deserve extra design attention:

1. **Visual bracket rendering** -- This is the single most complex UI component. Rendering a bracket tree that handles 4 to 32+ participants, scales responsively, shows BYEs cleanly, and allows click-to-select-winner is non-trivial. Budget 30-40% of frontend effort here.

2. **BYE distribution algorithm** -- Must correctly calculate next-power-of-2, distribute BYEs to top seeds, and spread them evenly across bracket halves. Incorrect BYE placement creates unfair brackets and is immediately visible to users.

3. **Seeding strategy extensibility** -- The OOP strategy pattern must define a clean interface so new strategies slot in without touching bracket generation logic. Get this interface right early.

4. **Cross-tournament records** -- The data model must be designed from day one even if the UI comes later. Retroactively extracting placement data from completed tournaments is painful.

## Sources

- [Gitnux: Top 10 Tournament Manager Software 2026](https://gitnux.org/best/tournament-manager-software/)
- [StriveCloud: 7 Tournament Maker Reviews](https://www.strivecloud.io/blog/tournament-maker-organizer-reviews)
- [CommonNinja: Comparison of Best Bracket-Making Apps](https://www.commoninja.com/blog/comparison-of-the-best-bracket-making-apps-based-on-features-ease-of-use-and-platforms)
- [BracketsNinja: Science Behind Effective Bracket Seeding](https://www.bracketsninja.com/blog/the-science-behind-effective-bracket-seeding)
- [Score7: How to Seed a Tournament Bracket](https://kb.score7.io/blog/guides/how-to-seed-a-tournament-bracket/)
- [Toornament Blog: Tournament Seeding and Placement](https://blog.toornament.com/2023/02/how-to-manage-your-tournament-seeding-and-placement/)
- [BracketsNinja: Single-Elimination Brackets Guide](https://www.bracketsninja.com/types/single-elimination-bracket)
- [Bracket (self-hosted): Open-source tournament system](https://docs.bracketapp.nl/)
- [GitHub: evroon/bracket](https://github.com/evroon/bracket)
- [Challonge: Bracket Module Instructions](https://challonge.com/module/instructions)
- [Nerdisa: Battlefy Review](https://nerdisa.com/battlefy/)
- [ScoreLeader: How Tournament Brackets Work](https://scoreleader.com/how-tournament-brackets-work/)
