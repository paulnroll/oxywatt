# Last ride power curve

## Purpose

Give a rider a direct way to open or calculate the power curve for the most
recent locally ended live ride in the diagnostic app.

## ADDED Requirements

### Requirement: Show the latest locally ended live ride

OxyWatt SHALL show the latest locally ended Karoo live session within the
existing bounded recent-session view, using its persisted local end receipt
time and a stable tie-break. The shortcut SHALL identify the session and
report when the view is loading, truncated without a match, or has no match.
Local end SHALL be presented as an OxyWatt observation.

#### Scenario: A live ride and an imported ride are present

- **WHEN** the rider opens OxyWatt with locally ended live rides, an interrupted live session and a newer imported FIT ride
- **THEN** the shortcut shows the locally ended live ride with the latest end receipt in the view
- **AND** the existing manual picker remains available

#### Scenario: No locally ended live ride is in the view

- **WHEN** the bounded view contains no locally ended live ride
- **THEN** the shortcut explains the absence, including the bounded scope when the list is truncated
- **AND** it offers no calculation

### Requirement: Calculate explicitly for the displayed session

OxyWatt SHALL request a calculation only on an explicit rider action. The
request SHALL target the displayed session UUID and pass existing eligibility,
storage and acquisition gates. OxyWatt SHALL show pending or running status
and the relevant refusal, unavailability or failure reason. A changed or
stale target SHALL require a fresh action before calculating a different ride.

#### Scenario: Calculate the displayed ride

- **WHEN** the rider taps Calculate for a current eligible ride
- **THEN** the app requests one calculation for that session and shows progress

#### Scenario: An active recording prevents calculation

- **WHEN** recording or storage state prevents calculation at request time
- **THEN** the app explains the refusal and leaves the ride available for later review

#### Scenario: The displayed ride cannot produce a curve

- **WHEN** the displayed ride is ineligible or its calculation yields no curve
- **THEN** the app reports the reason for that ride and does not substitute an older result

### Requirement: Open the matching saved curve

OxyWatt SHALL offer to open the available compatible saved result for the
displayed session. Reopening the app or opening that result SHALL be read-only.
Missing duration values SHALL retain their existing reasons.

#### Scenario: Open a saved result after reopening the app

- **WHEN** the displayed session has a compatible available saved curve
- **THEN** the rider can open the saved result for that same session without creating another analysis generation
