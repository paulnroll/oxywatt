# Live acquisition delta

## MODIFIED Requirements

### Requirement: Live observation creates no automatic physiological or history claim

Acquisition/readout SHALL preserve local lifecycle evidence independently of
analysis and SHALL make no claim of native save identity, physiological validity
or full history completeness. FIT imports SHALL retain distinct provenance.
Missing results SHALL remain unavailable. Mapping
R03/R07/R08/R09/R10/R12 → V09/V10/V11/V12/V16 and B04/B06.

#### Scenario: Finish a diagnostic live recording

- **WHEN** the recording ends locally and its inputs are committed
- **THEN** session persistence can be verified independently of any curve result
- **AND** no FIT reconciliation, native save or physiological acceptance is inferred

## ADDED Requirements

### Requirement: Register explicit local end for automatic curve analysis

The transaction that first commits a qualifying local end SHALL also register
the exact-UUID automatic curve intent defined by Last Ride. Replaying the
transaction SHALL preserve that intent's identity. Mapping
R03/R07/R09/R12 → V09/V11/V14/V15/V16/V17.

#### Scenario: An observed end commits with its analysis intent

- **WHEN** a qualifying live recording ends locally and its end transaction commits
- **THEN** its committed session and exactly one durable automatic intent refer to the same UUID
- **AND** acquisition evidence can be verified before or independently of a saved result

#### Scenario: End storage is blocked

- **WHEN** the local end is received but its transaction fails
- **THEN** the acquisition storage reason is visible and no automatic analysis is armed for that uncommitted end
- **AND** successful retry commits the end and its one intent together
