# Meeting Room Scheduler - README

## Overview

The Meeting Room Scheduler is a system designed to manage meeting room bookings across multiple rooms with varying capacities. It handles room reservations, participant notifications, calendar management, and booking strategies to ensure efficient utilization of meeting spaces.

---

## System Requirements

### 1. Multi-Room Capacity Management
- Support multiple meeting rooms, each with a defined capacity.
- Track room details (name, capacity, location, amenities).
- Prevent bookings that exceed room capacity.

### 2. Meeting Booking
- Book a room for a specific time slot (start time, end time, date).
- Specify the number of participants for capacity validation.
- Validate against overlapping bookings for the same room.

### 3. Participant Notifications
- Notify all participants when a meeting is created.
- Send alerts on meeting updates (time, room, or agenda changes).
- Notify participants on cancellation.
- Support multiple notification channels (email, in-app, SMS).

### 4. Availability & Calendar Tracking
- Maintain real-time room availability.
- Track each participant's personal calendar.
- Detect scheduling conflicts for participants.
- Provide availability lookup by room, time, or participant.

### 5. Booking Strategies
- Implement pluggable booking strategies:
    - First-Come, First-Serve (FCFS) - default strategy.
    - Priority-based (e.g., VIP or department priority).
    - Capacity-optimized (best-fit room selection).
- Strategy should be configurable/swappable.

### 6. Update & Cancellation Management
- Modify existing bookings (time, room, participants).
- Cancel bookings and free up the room.
- Handle cascading updates (participant calendars, notifications).

---

## High-Level Architecture

+-----------------------------------------------------+
|                   Client Interface                  |
|           (API / UI / CLI - pluggable)              |
+------------------------+----------------------------+
|
+------------------------v----------------------------+
|                Scheduler Service                    |
|  +--------------+  +--------------+  +-----------+  |
|  |Room Manager  |  |Booking Engine|  |Notifier   |  |
|  +--------------+  +--------------+  +-----------+  |
|  +--------------+  +--------------+  +-----------+  |
|  |Calendar Svc  |  |Strategy Mgr  |  |Data Store |  |
|  +--------------+  +--------------+  +-----------+  |
+-----------------------------------------------------+

---

## Core Entities

Entity     | Attributes
-----------|--------------------------------------------------
Room       | id, name, capacity, location, amenities
User       | id, name, email, calendar
Meeting    | id, title, organizer, participants[], roomId, startTime, endTime
Booking    | meetingId, roomId, timeSlot, status
TimeSlot   | startTime, endTime
Notification | id, recipientId, type, message, timestamp

---

## Core Workflows

### Booking a Meeting
1. User requests a booking with time slot, participants, and preferences.
2. System checks room availability and capacity.
3. System verifies participant calendar conflicts.
4. Booking strategy selects the best room (if multiple match).
5. Booking is confirmed and stored.
6. Participants are notified.

### Updating a Meeting
1. User submits changes (time, room, participants).
2. System revalidates availability and conflicts.
3. Booking is updated.
4. Affected participants are notified of changes.

### Cancelling a Meeting
1. User requests cancellation.
2. Booking status is set to CANCELLED.
3. Room becomes available for the time slot.
4. Participant calendars are cleared for that event.
5. Participants are notified.

