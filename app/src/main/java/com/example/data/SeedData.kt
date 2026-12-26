package com.example.data

object SeedData {
    val emergencyContacts = listOf(
        EmergencyContactItem("ec_gate", "Main Gate Security", "24x7 Security Desk (Demo)", "000-000-0401", "24 Hours"),
        EmergencyContactItem("ec_manager", "Society Manager", "Office & Operations (Demo)", "000-000-0402", "9 AM - 7 PM"),
        EmergencyContactItem("ec_chairman", "Committee Chair", "Escalations & Notices (Demo)", "000-000-0403", "8 AM - 9 PM"),
        EmergencyContactItem("ec_police", "Police Helpline (Placeholder)", "Emergency Response Demo", "000-000-0901", "24 Hours"),
        EmergencyContactItem("ec_ambulance", "Ambulance / Medical (Placeholder)", "Emergency Medical Demo", "000-000-0902", "24 Hours"),
        EmergencyContactItem("ec_fire", "Fire Brigade (Placeholder)", "Fire Emergency Demo", "000-000-0903", "24 Hours"),
        EmergencyContactItem("ec_electrician", "Technician One", "Society Electrician (Demo)", "000-000-0404", "8 AM - 8 PM"),
        EmergencyContactItem("ec_plumber", "Technician Two", "Society Plumber (Demo)", "000-000-0405", "8 AM - 8 PM")
    )

    val residents = listOf(
        mapOf(
            "docId" to "flat_u101",
            "flatNo" to "Unit-101",
            "ownerName" to "Alex Sample",
            "phone" to "000-000-0101",
            "floor" to "1st Floor",
            "vehiclesSummary" to "2 (1 Two-wheeler, 1 Four-wheeler)",
            "vehicleNumbers" to "DEMO-0001, DEMO-0002",
            "pets" to "1 Dog",
            "familyMembers" to 4L,
            "occupancy" to "Owner Occupied",
            "maintenanceStatus" to "1 Bill Overdue (Jan 2026)",
            "emergencyContact" to "000-000-0199"
        ),
        mapOf(
            "docId" to "flat_u102",
            "flatNo" to "Unit-102",
            "ownerName" to "Jordan Example",
            "phone" to "000-000-0102",
            "floor" to "1st Floor",
            "vehiclesSummary" to "1 Four-wheeler",
            "vehicleNumbers" to "DEMO-0003",
            "pets" to "None",
            "familyMembers" to 3L,
            "occupancy" to "Owner Occupied",
            "maintenanceStatus" to "Paid (March 2026)",
            "emergencyContact" to "000-000-0198"
        ),
        mapOf(
            "docId" to "flat_u103",
            "flatNo" to "Unit-103",
            "ownerName" to "Taylor Resident",
            "phone" to "000-000-0103",
            "floor" to "1st Floor",
            "vehiclesSummary" to "2 Two-wheelers",
            "vehicleNumbers" to "DEMO-0004",
            "pets" to "None",
            "familyMembers" to 4L,
            "occupancy" to "Tenant Occupied",
            "maintenanceStatus" to "Paid (March 2026)",
            "emergencyContact" to "000-000-0197"
        ),
        mapOf(
            "docId" to "flat_u104",
            "flatNo" to "Unit-104",
            "ownerName" to "Morgan Placeholder",
            "phone" to "000-000-0104",
            "floor" to "1st Floor",
            "vehiclesSummary" to "1 Four-wheeler",
            "vehicleNumbers" to "DEMO-0005",
            "pets" to "1 Cat",
            "familyMembers" to 2L,
            "occupancy" to "Owner Occupied",
            "maintenanceStatus" to "Paid (March 2026)",
            "emergencyContact" to "000-000-0196"
        ),
        mapOf(
            "docId" to "flat_u105",
            "flatNo" to "Unit-105",
            "ownerName" to "Casey Demo",
            "phone" to "000-000-0105",
            "floor" to "1st Floor",
            "vehiclesSummary" to "1 Four-wheeler, 1 Two-wheeler",
            "vehicleNumbers" to "DEMO-0006",
            "pets" to "None",
            "familyMembers" to 5L,
            "occupancy" to "Owner Occupied",
            "maintenanceStatus" to "Paid (March 2026)",
            "emergencyContact" to "000-000-0195"
        ),
        mapOf(
            "docId" to "flat_u106",
            "flatNo" to "Unit-106",
            "ownerName" to "Riley Sample",
            "phone" to "000-000-0106",
            "floor" to "1st Floor",
            "vehiclesSummary" to "1 Two-wheeler",
            "vehicleNumbers" to "DEMO-0007",
            "pets" to "None",
            "familyMembers" to 3L,
            "occupancy" to "Owner Occupied",
            "maintenanceStatus" to "Paid (March 2026)",
            "emergencyContact" to "000-000-0194"
        ),
        mapOf(
            "docId" to "flat_u203",
            "flatNo" to "Unit-203",
            "ownerName" to "Alex Sample",
            "phone" to "000-000-0101",
            "floor" to "2nd Floor",
            "vehiclesSummary" to "1 Four-wheeler",
            "vehicleNumbers" to "DEMO-0001",
            "pets" to "None",
            "familyMembers" to 4L,
            "occupancy" to "Owner Occupied",
            "maintenanceStatus" to "Paid (March 2026)",
            "emergencyContact" to "000-000-0199"
        )
    )

    val visitors = listOf(
        mapOf(
            "docId" to "vis_sample_1",
            "name" to "Guest Alpha",
            "flatNo" to "Unit-101",
            "vehicleNo" to "DEMO-1001",
            "purpose" to "Parcel Delivery",
            "category" to "Delivery",
            "phone" to "000-000-0201",
            "notes" to "Sample parcel waiting at main gate",
            "status" to "PENDING",
            "timeIn" to "02:35 PM",
            "timeOut" to ""
        ),
        mapOf(
            "docId" to "vis_sample_2",
            "name" to "Courier Beta",
            "flatNo" to "Unit-302",
            "vehicleNo" to "DEMO-1002",
            "purpose" to "Food Delivery",
            "category" to "Delivery Boy",
            "phone" to "000-000-0202",
            "notes" to "Completed delivery",
            "status" to "OUT",
            "timeIn" to "02:10 PM",
            "timeOut" to "02:25 PM"
        ),
        mapOf(
            "docId" to "vis_sample_3",
            "name" to "Visitor Gamma",
            "flatNo" to "Unit-105",
            "vehicleNo" to "DEMO-1003",
            "purpose" to "For Casey Demo",
            "category" to "Visitor",
            "phone" to "000-000-0203",
            "notes" to "Family guest",
            "status" to "IN",
            "timeIn" to "01:28 PM",
            "timeOut" to ""
        ),
        mapOf(
            "docId" to "vis_sample_4",
            "name" to "Staff Delta",
            "flatNo" to "Unit-203, Unit-204 & Unit-205",
            "vehicleNo" to "",
            "purpose" to "Daily Staff",
            "category" to "Maid",
            "phone" to "000-000-0204",
            "notes" to "Regular morning shift",
            "status" to "OUT",
            "timeIn" to "08:00 AM",
            "timeOut" to "11:40 AM"
        ),
        mapOf(
            "docId" to "vis_sample_5",
            "name" to "Technician One",
            "flatNo" to "Unit-501",
            "vehicleNo" to "DEMO-1005",
            "purpose" to "Fix switch",
            "category" to "Electrician",
            "phone" to "000-000-0205",
            "notes" to "Society maintenance call",
            "status" to "OUT",
            "timeIn" to "10:00 AM",
            "timeOut" to "10:55 AM"
        )
    )

    val bills = listOf(
        mapOf(
            "docId" to "bill_jan_2026",
            "flatNo" to "Unit-101",
            "monthLabel" to "Jan 2026",
            "dueDate" to "01/01/2026",
            "amount" to 2000L,
            "fine" to 0L,
            "status" to "OVERDUE",
            "receiptNo" to ""
        ),
        mapOf(
            "docId" to "bill_feb_2026",
            "flatNo" to "Unit-101",
            "monthLabel" to "Feb 2026",
            "dueDate" to "01/02/2026",
            "amount" to 2000L,
            "fine" to 0L,
            "status" to "PAID",
            "receiptNo" to "DH-2026-02"
        ),
        mapOf(
            "docId" to "bill_mar_2026",
            "flatNo" to "Unit-101",
            "monthLabel" to "Mar 2026",
            "dueDate" to "01/03/2026",
            "amount" to 2000L,
            "fine" to 0L,
            "status" to "PAID",
            "receiptNo" to "DH-2026-03"
        )
    )

    val guards = listOf(
        mapOf(
            "docId" to "guard_alpha",
            "name" to "Guard Alpha",
            "phone" to "000-000-0301",
            "agency" to "from Demo Security Services",
            "altPhone" to "000-000-0311",
            "shift" to "Day Shift",
            "status" to "ACTIVE"
        ),
        mapOf(
            "docId" to "guard_beta",
            "name" to "Guard Beta",
            "phone" to "000-000-0302",
            "agency" to "from Sample Watch Agency",
            "altPhone" to "000-000-0312",
            "shift" to "Night Shift",
            "status" to "ACTIVE"
        ),
        mapOf(
            "docId" to "guard_gamma",
            "name" to "Guard Gamma",
            "phone" to "000-000-0303",
            "agency" to "Self-employed",
            "altPhone" to "000-000-0313",
            "shift" to "Day Shift",
            "status" to "ACTIVE"
        ),
        mapOf(
            "docId" to "guard_delta",
            "name" to "Guard Delta",
            "phone" to "000-000-0304",
            "agency" to "from Demo Security Services",
            "altPhone" to "000-000-0314",
            "shift" to "Night Shift",
            "status" to "ACTIVE"
        )
    )

    val notices = listOf(
        mapOf(
            "docId" to "notice_water",
            "title" to "Overhead Water Tank Cleaning",
            "body" to "Cleaning of Blocks 1 & 2 overhead tanks is scheduled for Sunday from 9:00 AM to 1:00 PM. Please store water in advance.",
            "category" to "Maintenance",
            "dateLabel" to "21 Dec 2026",
            "pinned" to true
        ),
        mapOf(
            "docId" to "notice_agm",
            "title" to "Annual General Meeting (AGM)",
            "body" to "All flat owners are invited to the Clubhouse Hall on 5th January at 10:30 AM to review the annual society budget and solar upgrade.",
            "category" to "Committee",
            "dateLabel" to "18 Dec 2026",
            "pinned" to true
        ),
        mapOf(
            "docId" to "notice_parking",
            "title" to "EV Charging & Sticker Drive",
            "body" to "Residents with four-wheelers are requested to collect updated RFID parking stickers from the society office by 31st December.",
            "category" to "Parking",
            "dateLabel" to "14 Dec 2026",
            "pinned" to false
        )
    )

    val complaints = listOf(
        mapOf(
            "docId" to "comp_light",
            "title" to "Lobby LED Light Flickering",
            "description" to "First floor corridor LED near Lift 2 has been flickering since yesterday evening.",
            "flatNo" to "Unit-101",
            "category" to "Electrical",
            "status" to "OPEN"
        ),
        mapOf(
            "docId" to "comp_lift",
            "title" to "Block 3 Lift Door Sensor Slow",
            "description" to "Lift door takes several seconds to close on floor 4. Needs technician check.",
            "flatNo" to "Unit-302",
            "category" to "Elevator",
            "status" to "IN_PROGRESS"
        ),
        mapOf(
            "docId" to "comp_water",
            "title" to "Low Water Pressure in Evening",
            "description" to "Issue resolved after valve replacement on Block 1 booster pump.",
            "flatNo" to "Unit-105",
            "category" to "Plumbing",
            "status" to "RESOLVED"
        )
    )

    val bookings = listOf(
        mapOf(
            "docId" to "book_club",
            "amenity" to "Clubhouse Hall",
            "dateLabel" to "28 Dec 2026",
            "timeSlot" to "06:00 PM - 10:00 PM",
            "flatNo" to "Unit-101",
            "status" to "PENDING"
        ),
        mapOf(
            "docId" to "book_lawn",
            "amenity" to "Society Garden Lawn",
            "dateLabel" to "10 Jan 2027",
            "timeSlot" to "05:00 PM - 09:00 PM",
            "flatNo" to "Unit-104",
            "status" to "APPROVED"
        )
    )

    val fines = listOf(
        mapOf(
            "docId" to "fine_parking",
            "flatNo" to "Unit-101",
            "reason" to "Visitor car parked in fire lane overnight",
            "amount" to 500L,
            "dateLabel" to "15 Dec 2026",
            "status" to "UNPAID"
        ),
        mapOf(
            "docId" to "fine_waste",
            "flatNo" to "Unit-103",
            "reason" to "Unsegregated dry/wet waste disposal",
            "amount" to 200L,
            "dateLabel" to "04 Dec 2026",
            "status" to "PAID"
        )
    )
}
