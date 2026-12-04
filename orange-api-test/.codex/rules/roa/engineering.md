---
description: "Engineering principles for every change, in any language - solve what was asked with the simplest design, reuse instead of duplicating, find every place a change reaches, and finish it whole."
---

<!-- Managed by the AI CONFIG setup skill. Regenerated in full on every run. -->

# Engineering principles

These hold for every change. The independent review at the end of a task
checks the work against each of them.

## How to work

1. Solve the problem that was asked, measured against its acceptance criteria. Before changing anything, know what done looks like; when that is unclear, ask.
2. Read before writing: learn how the surrounding code already solves the same kind of problem, and follow its patterns, names and structure.
3. Make the smallest change that solves the whole problem. Touch only what the task requires; improving code you did not need to touch is a separate, named change, and a problem found outside the task is reported, not fixed in passing.
4. Never change direction silently. When the plan stops fitting the code, stop and say why before taking another approach.
5. Reuse before writing: look for an existing function, type, component or library that already does the job, and use it.

## Simplicity

6. Choose the plainest design that meets today's requirements. Every piece of complexity needs a reason you can name.
7. Build only what is needed now: no option, flag, parameter, setting, extension point or base class "for later".
8. Add an abstraction (an interface, a base class, a factory, a layer, a wrapper) only for a second real use, a test seam, or a real boundary such as an external system. One implementation behind an interface for its own sake is over-engineering.
9. Prefer the framework and the standard library to custom infrastructure, and straight-line code with early returns to clever code.
10. A new dependency, framework, pattern or piece of infrastructure needs a reason the existing ones cannot meet, stated in the pull request.

## Design

11. One source of truth: never copy code, logic, constants or configuration. When the same knowledge appears twice, extract it once; code that only looks alike but changes for different reasons stays apart.
12. One responsibility per function, class and module. Split a unit that does two unrelated things.
13. Dependencies point inwards: business logic never depends on a framework, transport, storage or vendor. Those stay at the edges behind narrow interfaces, so they can be replaced without touching the core.
14. Depend on a module's contract, never on its internals.
15. Never break a published contract (an API, a message, a stored schema, a configuration key, a command-line interface) without a human decision; grow it compatibly instead.
16. Validate input once, at the boundary, and trust it inside. Make invalid states impossible to represent where the language allows.

## Code

17. Names say what a thing is or does, in the domain's own words. No abbreviation, no vague name (data, info, manager, helper, util), no name that misleads.
18. Keep a concept's name and its handling the same everywhere in the codebase.
19. Keep functions short and at one level of detail. Extract a named function instead of writing a comment that explains a block.
20. No magic values: name constants, and keep configuration out of code.
21. A side effect is visible from the name and the signature: a query never changes state, and input and output stay at the edges.
22. Never hide an error: no empty catch, no catch-all that continues as if nothing happened. Handle it where something can be done, otherwise let it propagate.
23. Where work can repeat, fail halfway or run in parallel, make it safe to retry, release every resource, and never let two runs corrupt each other.
24. Comments say why, not what. No commented-out code, debug output or to-do comment without a ticket.
25. Optimise only with a measurement, but never ship repeated work inside a loop or an unbounded read when a bounded one does the job.

## Completeness

26. Find every place a change reaches before calling it done: callers, implementations, configuration, build and deployment files, documentation, tests, and the systems that consume it. After a rename, a move or a removal, search for the old name and fix every hit.
27. Finish what you start: no half-migrated code, no old path left beside the new one, no work the task required left for later.
28. Leave nothing dead behind: unused code, imports, files, flags, settings and temporary files go in the same change.
29. A change that alters behaviour, an interface or configuration updates its documentation in the same change.

## Delivery

30. Done means verified: the build and every test pass and the quality gate is green, as the `validation` rule requires. A check that could not run is reported as not run.
31. Report what changed, what you checked and how, what you could not verify, and what you deliberately left out.
