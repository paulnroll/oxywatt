## ADDED Requirements

### Requirement: Saved training response for a workout

OxyWatt SHALL associate a training response outcome with the exact workout
and its analysis configuration. A numeric outcome SHALL state heart rate in
bpm and the associated power workload.

#### Scenario: An eligible workout result is reopened

- **WHEN** a result is saved for an eligible workout and the app is reopened
- **THEN** the app shows that workout's authoritative generation and workload

#### Scenario: The latest workout cannot contribute a result

- **WHEN** paired coverage or comparable blocks are insufficient
- **THEN** the latest workout shows the specific unavailable reason

### Requirement: Comparable saved training response history

OxyWatt SHALL display dated points from compatible saved numeric results in
chronological order. Points SHALL carry the same workload, method and cohort.

#### Scenario: A different method or cohort has saved results

- **WHEN** the current history series is displayed
- **THEN** each point represents one compatible authoritative workout result
- **AND** incompatible runs and superseded outcomes are excluded from the series


#### Scenario: An unavailable workout interrupts the series

- **WHEN** an unavailable workout falls between comparable saved numeric results
- **THEN** the chart shows a break in the line at that workout
