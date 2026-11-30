# Last Ride power curve delta

## RENAMED Requirements

- FROM: ### Requirement: Calculate explicitly for the displayed session
- TO: ### Requirement: Coordinate automatic calculation and rider requests for the exact session

## MODIFIED Requirements

### Requirement: Coordinate automatic calculation and rider requests for the exact session

The existing worker SHALL arbitrate automatic and manual work by exact UUID
under the same committed Idle, storage and acquisition gates. There SHALL be
at most one active curve job. A valid same-UUID Calculate SHALL join
outstanding automatic work. Different-UUID manual requests SHALL keep their
identity and be refused as busy while a job is active. Stale Last Ride actions
SHALL require a fresh tap.

#### Scenario: Calculate the displayed ride

- **WHEN** the rider taps Calculate for a current eligible ride
- **THEN** the worker requests or joins calculation for that exact UUID and shows its progress

#### Scenario: An active recording prevents calculation

- **WHEN** recording or storage prevents a manual calculation at request time
- **THEN** the app explains the refusal and retains the ride for later review

#### Scenario: The displayed ride cannot produce a curve

- **WHEN** the displayed ride is ineligible or its replay produces no curve
- **THEN** the app shows that ride's reason without substituting an older result

#### Scenario: The exact ride ends while another ride is selected

- **WHEN** a qualifying ride ends and the user has selected an older ride in the manual picker
- **THEN** the worker calculates for the ended ride's UUID when the gates allow
- **AND** repeat Idle and same-UUID Calculate create no duplicate generation

#### Scenario: The process stops after allocating a pending generation

- **WHEN** the worker restarts with a matching durable pending intent and later observes healthy committed Idle
- **THEN** it continues the same generation for that UUID
- **AND** reopening Last Ride alone does not enqueue a calculation

#### Scenario: Another ride starts before the curve is saved

- **WHEN** recording starts while automatic work is queued or running
- **THEN** acquisition has priority and unfinished automatic work waits for a new eligible Idle opportunity with its identity preserved
- **AND** Last Ride shows that the displayed ride's calculation is waiting until recording ends
- **AND** when another ended ride becomes the displayed candidate, the older task cannot replace its status or result

### Requirement: Open the matching saved curve

OxyWatt SHALL show queued, running, deferred, storage-blocked, failed or
unavailable status for the displayed UUID. It SHALL offer the compatible
committed saved result for that UUID. Opening the app or the saved detail
SHALL remain read-only. Older results SHALL NOT substitute for the displayed
ride.

#### Scenario: Power is missing or interrupted

- **WHEN** the displayed ride has gaps and replay cannot support any configured duration with confirmed contiguous coverage
- **THEN** Last Ride reports insufficient continuous power coverage and offers no saved curve for that outcome
- **AND** with some supported durations the saved curve exposes those durations and the reasons for the others

#### Scenario: Saving the result is blocked

- **WHEN** allocation or completion is blocked by storage
- **THEN** Last Ride shows storage blocked for the displayed target and retains the pending intent without reporting success
- **AND** recovery uses the same request and any allocated generation

#### Scenario: Open a saved result after reopening the app

- **WHEN** the displayed ride has a compatible committed saved curve
- **THEN** the rider can open it for the same UUID without creating another analysis generation

## ADDED Requirements

### Requirement: Qualify newly committed observed Karoo ends

Automatic work SHALL require a newly committed `ENDED_LOCALLY` transition of
an unambiguous `OBSERVED_START` Karoo live session with compatible live curve
provenance. Coverage SHALL be evaluated by the existing replay.

#### Scenario: Idle without a qualifying end

- **WHEN** Idle is repeated or first observed without a qualifying transition
- **THEN** no automatic request is created
- **AND** cold attach, interrupted or ambiguous sessions, FIT, unsupported provenance and pre-feature ends are excluded

### Requirement: Preserve automatic generation identity across retries

Each automatic intent SHALL allocate at most one generation across retries
and process restart. A compatible available result SHALL satisfy the intent.
A terminal outcome SHALL close the automatic request. A permitted explicit
retry after definitive failure MAY create a separate rider request.

#### Scenario: Terminal acknowledgement is lost

- **WHEN** the worker restarts after the terminal write commits but before acknowledgement
- **THEN** it reads back the terminal outcome and creates no replacement generation
