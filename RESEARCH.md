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

## Button inventory (verified from MJ-12D product photographs and product page)
The keypad arrangement below matches the MJ-12D front-view references, not a DJ-120D or MJ-120D layout.

- Upper function row: DISP, ▶, +/−, √, MU, GT.
- Check controls: AUTO REVIEW, CORRECT, ▲, ▼, with 150 STEPS CHECK marking.
- Numeric: 0–9, 00, decimal point.
- Arithmetic: +, −, ×, ÷, =.
- Percent and clear: %, C, AC.
- Memory: MRC, M−, M+.
- The official product page lists regular percent, square root, mark-up, sign change, key rollover, double-zero and shift key.
- The official manual identifies = and % as finalize operations, and documents calculation-memory review and correction.

## Memory and GT
The official product page confirms one independent memory and Grand Total. The product photograph shows MRC, M− and M+ keys. The manual confirms the rear Memory Clear button clears calculation memory and independent memory. It also explicitly states that pressing = twice clears Grand Total memory. The double-press MRC recall/clear convention is common on Casio desk calculators but the accessible MJ-12D guide text does not explicitly specify that front-key sequence; treat this specific MRC behaviour as provisional pending hardware comparison.

## Verified key layout reference
A front-view MJ-12D photograph is available at:
- https://www.satyamstationers.com/cdn/shop/products/61nF7J8XREL._AC_SL1500.jpg?v=1675588663&width=1445
- https://www.sitaramstationers.com/wp-content/uploads/2022/10/CASIO-MJ-12D-2.jpg
These are reseller-hosted product photographs used only to inspect key placement and legends. Casio's official page remains the authority for specifications.

## Verified behaviours added to the implementation
- Percentage examples in the MJ-12D guide include 100 × 5% = 5, 30 ÷ 60% = 50, and 480 MU 25% = 640 followed by = 160.
- The guide states = and % finalize a calculation.
- GT accumulates completed calculation results; pressing = twice clears GT memory.
- C exits review mode. AC clears calculation memory and restarts the step count.
- The manual's worked Check & Correct example documents review navigation, one-step correction of numeric values and arithmetic command keys, and recomputation of the final result.

## Unverified / assumptions
- Exact decimal-place/rounding mode and internal arithmetic precision of the physical LCD.
- Exact DISP cycle and all localized separator modes; this build currently toggles Indian/Western grouping only.
- Whether MRC double-press clears independent memory on every MJ-12D regional revision; the photo verifies MRC, while the accessible MJ-12D manual's rear reset button is the documented full memory clear.
- Exact GT accumulation for non-standard operations such as square root and MU's profit follow-up.
- Exact hardware timing and sound behaviour of AUTO REVIEW; app uses a timed visual review.
- Full parity of the CORRECT field-selection display/flash behaviour and edge cases.

## References
- Casio India MJ-12D: https://www.casio.com/in/basic-calculators/product.MJ-12D/1000/
- Casio International MJ-12D Check & Correct description: https://www.casio-intl.com/asia/en/calc/products/MJ-12D/
- Casio MU key explanation (markup concept): https://www.casio.com/intl/support/calculators/faq/article/00/06/83/26/
- Casio International MJ-12D: https://www.casio-intl.com/asia/en/calc/products/MJ-12D/
- MJ-12D User Guide (HDCOD394404 / SA1401-B): https://5.imimg.com/data5/SELLER/Doc/2025/12/570042945/YR/NP/SP/116455108/casio-mj12d.pdf
- Additional guide text: https://www.manualslib.com/manual/2237129/Casio-Mj-12d.html

This research-based simulator is not a claim of hardware-verified 1:1 equivalence.
