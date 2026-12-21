# MJ-12D Research Notes

Research snapshot: 2026-12-21. The target is specifically **Casio MJ-12D**; MJ-120D and DJ-120D documentation is not treated as authoritative.

## Verified from Casio India product page
- 12-digit display; extra-large LCD; function command signs; 3-digit comma markers.
- 150-step check feature.
- Mini desk type; dimensions 140 × 123 × 30.1 mm.
- Solar + LR44 battery; approximate battery life 3 years; auto power off.
- One independent memory and Grand Total (GT).
- Key characteristics: key rollover, double-zero key, shift key (▶), sign change (+/−), mark-up.
- Product page lists basic calculation, regular percent, and square root.

## Verified from MJ-12D user guide (HDCOD394404 / SA1401-B)
- Calculation steps accumulate until AC or 150 steps; AC clears calculation memory and restarts step numbering.
- Finalize operations include = and %.
- Review: after finalizing, down-arrow reviews from first step; up-arrow reviews from last step; Auto Review scrolls; C exits review.
- Correct: CORRECT enters editing; only numeric values and arithmetic command keys (+, −, ×, ÷) can be edited, and only one step is edited at a time. CORRECT exits editing; review the last step for the new result. The result itself cannot be directly overwritten.
- An error during calculation input or editing clears calculation memory.
- Steps cannot be inserted in the middle of a calculation.
- Solar + LR44; auto power-off after approximately six minutes; operating temperature 0–40°C; approximate weight 130g.
- The guide documents localized number formats and DISP selection.

## Button inventory (evidence level)
- Numeric: 0–9, 00, decimal point.
- Arithmetic: +, −, ×, ÷, =.
- Clear/edit: AC, C, CORRECT, ▶ (shift/backspace role inferred from product feature; exact interaction needs device comparison).
- Review: ▲, ▼, AUTO REVIEW.
- Other: %, +/−, GT, independent memory keys.
- Square root and mark-up are listed on the current official product page; exact key legend/sequence is not fully readable in the available guide copy and is treated as unverified for interaction parity.

## Memory and GT
The product page verifies one independent memory and GT. The available guide excerpt confirms the rear Memory Clear button clears independent memory and calculation memory. Exact front-panel memory key labels and GT accumulation trigger rules require direct physical comparison; simulator exposes MC/MR/M+/M− and GT as conventional controls and they are provisional.

## Unverified / assumptions
- Exact percent semantics for all operator combinations.
- Exact decimal-place/rounding mode and internal arithmetic precision.
- Whether square-root and mark-up map to visible keys on every regional revision.
- Precise GT reset/accumulation rules.
- Full correct-mode editing state machine and replay semantics.
- Exact physical key positions/colours for the currently sold regional revision.

## References
- Casio India MJ-12D: https://www.casio.com/in/basic-calculators/product.MJ-12D/1000/
- Casio International MJ-12D: https://www.casio-intl.com/asia/en/calc/products/MJ-12D/
- MJ-12D User Guide (HDCOD394404 / SA1401-B): https://5.imimg.com/data5/SELLER/Doc/2025/12/570042945/YR/NP/SP/116455108/casio-mj12d.pdf
- Additional guide text: https://www.manualslib.com/manual/2237129/Casio-Mj-12d.html

This research-based simulator is not a claim of hardware-verified 1:1 equivalence.
