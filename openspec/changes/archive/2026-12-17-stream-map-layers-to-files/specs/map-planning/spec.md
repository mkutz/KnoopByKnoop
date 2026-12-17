# Spec Delta

## ADDED Requirements

### Requirement: Map layers built within little memory
Building a knot network's knots, straight connections and courses for the map SHALL NOT need the whole layer in memory at once: the memory a build needs beyond the network itself SHALL stay about the same however large the network is. A layer SHALL be the same as before, so layers kept from an earlier version stay valid, and a build that does not finish SHALL leave no layer behind. Two builds of the same layer at once SHALL both finish with that layer.

#### Scenario: Courses after a data update
- **WHEN** the hiking network's geometry was updated and the app builds its courses on an Android phone whose apps may use 192 MB of Java heap
- **THEN** the courses are shown without the app running out of memory

#### Scenario: Same layers as before
- **WHEN** the knots, straight connections and courses of a network are built
- **THEN** each is byte for byte the same as the one built by the previous version

#### Scenario: Build that does not finish
- **WHEN** building a layer fails partway
- **THEN** no layer is kept, and the next start builds it again

#### Scenario: Same layer built twice at once
- **WHEN** a layer is built while another build of the same layer is still running
- **THEN** both builds finish, and the layer is kept once

### Requirement: One network in memory at a time
On Android, switching between the cycling and the hiking network SHALL let go of the previous network before the new one is read, so only one network is in memory at a time. A network SHALL be read only once at a time: when the data sync reports while a switch reads its network, the app SHALL wait for that read before checking whether the network has to be read again. The map SHALL keep its place meanwhile.

#### Scenario: Switching networks on a phone with little memory
- **WHEN** the app runs on an Android phone that gives an app only 192 MB of Java heap, and the user switches between the networks ten times
- **THEN** every switch shows the new network with its courses, without the app crashing

#### Scenario: Sync report during a switch
- **WHEN** the user switches to the hiking network shortly after the start, while the data sync is still reporting, and its layers are not cached yet
- **THEN** the hiking network is read once, and the app shows its knots and courses without crashing
