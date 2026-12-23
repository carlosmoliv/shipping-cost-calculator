# Weight Tiers

**As an online retailer, I want shipping costs calculated from parcel weight using tiered pricing, so that heavier parcels are charged appropriately.**

## Rules and Examples

### Rule: Must set a flat base rate from the parcel's weight tier, with tier boundaries lower-bound inclusive

| Weight | Base rate | Why this row |
|---|---|---|
| 0.75 kg | £2.99 | Normal — under 1kg |
| 1 kg | £4.99 | Boundary — 1kg enters the 1–5kg tier |
| 5 kg | £8.99 | Boundary — 5kg enters the 5–20kg tier |
| 20 kg | £8.99 | Boundary — top of the flat tier (surcharge £0 here) |

Boundaries are lower-bound inclusive: exactly 1kg is charged £4.99, exactly 5kg is charged £8.99.

---

### Rule: Must add a surcharge of £0.50 per kilogram over 20kg, on top of the £8.99 base

The surcharge is linear on the exact overage: £8.99 + (£0.50 × (weight − 20)), with the result rounded to 2 decimal places, HALF_UP.

| Weight | Calculation | Total |
|---|---|---|
| 25 kg | £8.99 + (£0.50 × 5) | £11.49 |
| 22.4 kg | £8.99 + (£0.50 × 2.4) | £10.19 |
| 25.33 kg | £8.99 + (£0.50 × 5.33) = £8.99 + £2.665 | £11.66 |
| 20 kg | £8.99 + (£0.50 × 0) | £8.99 |
| 50 kg | £8.99 + (£0.50 × 30) | £23.99 |

The **25.33 kg** row is the rounding boundary: £11.655 rounds HALF_UP to £11.66. The **20 kg** row is the counter-example — at exactly 20kg no surcharge applies.

---

### Rule: Must reject a parcel whose weight is zero, negative, or above 50kg

Accepted range is 0kg (exclusive) to 50kg (inclusive).

| Weight | Outcome |
|---|---|
| 0.01 kg | Accepted — charged £2.99 (under-1kg tier) |
| 50 kg | Accepted — the maximum valid weight |
| 0 kg | Rejected as invalid |
| −2 kg | Rejected as invalid |
| 50.01 kg | Rejected — above the 50kg maximum |

The **50 kg** row is the upper boundary (accepted); **50.01 kg** is the counter-example just over it (rejected).

---

## Resolved decisions (for implementation)

- **Fractional surcharge:** Linear on exact overage — £0.50 × (weight − 20), with the resulting base rate rounded to 2dp HALF_UP.
- **Maximum weight:** 50kg inclusive; anything above is rejected.
- **Out of scope:** Zone multipliers and free-shipping logic (separate specs); this spec covers the weight-based base rate only.
