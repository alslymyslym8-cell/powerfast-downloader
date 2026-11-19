# Master Feature Database — All Features (Markdown view)

Single source of truth: `PROJECT_CONTROL/FEATURE_REGISTRY.csv`. This file is the readable view, regenerated from the registry after every batch.

Features recorded: **0** (no research has been performed).

## Record format

The fields below are the columns of `FEATURE_REGISTRY.csv`, in order.

| Field | Notes |
|---|---|
| feature_id | Permanent, `F-<DOMAIN>-####` |
| standardized_feature_name | |
| detailed_description | |
| functional_category · subcategory | |
| source_app_ids · source_platform | Application IDs |
| evidence_ids | EV IDs, resolved in `Feature_Traceability.csv` |
| verification_status | Verified and implemented · Officially documented, not independently verified · Advertised but unclear · Experimental · Unavailable · Unknown |
| evidence_class | A–F; the strongest class among the feature's evidence records |
| android_feasibility | Free-text assessment with the platform mechanism and limits |
| implementation_class | Android-native · Requires native Android integration · Requires backend infrastructure · Requires third-party service · Requires external application · Restricted or infeasible |
| technical_dependencies | |
| legal_restrictions | Copyright, DRM, service terms |
| channel_restrictions | Which distribution channel restricts the feature, and the policy source. A channel restriction never removes a feature from the baseline (decision D-012) |
| scope_status | IN SCOPE, DEFERRED (dedicated security) or OUT OF CURRENT SCOPE (payment), per Research_Standards §25. A feature in an excluded area is still recorded, never discarded |
| security_implications | Essential safety only (Research_Standards §24) |
| performance_implications | |
| development_complexity | |
| priority | P0–P4, assigned in Phase 8 |
| implementation_considerations | |
| acceptance_criteria | |
| testing_requirements | |
| related_feature_ids | |
| duplicate_or_overlap_feature_ids | With the technical distinction stated |
| date_added · last_updated | |

## Features by domain

(empty)
