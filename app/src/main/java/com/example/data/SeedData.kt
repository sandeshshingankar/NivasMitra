package com.example.data

object SeedData {
    val emergencyContacts = listOf(
        EmergencyContactItem("ec_gate", "Main Gate Security", "24x7 Security Desk", "9870843210", "24 Hours"),
        EmergencyContactItem("ec_manager", "Society Manager", "Office & Operations", "9822098765", "9 AM - 7 PM"),
        EmergencyContactItem("ec_chairman", "Committee Chairman", "Escalations & Notices", "9850112233", "8 AM - 9 PM"),
        EmergencyContactItem("ec_police", "Police Helpline", "Emergency Response", "100", "24 Hours"),
        EmergencyContactItem("ec_ambulance", "Ambulance / Medical", "Emergency Medical", "108", "24 Hours"),
        EmergencyContactItem("ec_fire", "Fire Brigade", "Fire Emergency", "101", "24 Hours"),
        EmergencyContactItem("ec_electrician", "Sunil Kumar", "Society Electrician", "9810723456", "8 AM - 8 PM"),
        EmergencyContactItem("ec_plumber", "Mahesh Shinde", "Society Plumber", "9765412398", "8 AM - 8 PM")
    )

    val residents = listOf(
        mapOf(
            "docId" to "flat_a101",
            "flatNo" to "A-101",
            "ownerName" to "Sandesh Shingankar",
            "phone" to "9876543210",
            "floor" to "1st Floor",
            "vehiclesSummary" to "2 (1 Two-wheeler, 1 Four-wheeler)",
            "vehicleNumbers" to "MH12AB1234, MH14CD4521",
            "pets" to "1 Dog",
            "familyMembers" to 4L,
            "occupancy" to "Owner Occupied",
            "maintenanceStatus" to "1 Bill Overdue (Jan 2026)",
            "emergencyContact" to "9845601122"
        ),
        mapOf(
            "docId" to "flat_a102",
            "flatNo" to "A-102",
            "ownerName" to "Mrs. Sneha Kulkarni",
            "phone" to "9822334455",
            "floor" to "1st Floor",
            "vehiclesSummary" to "1 Four-wheeler",
            "vehicleNumbers" to "MH12KL8890",
            "pets" to "None",
            "familyMembers" to 3L,
            "occupancy" to "Owner Occupied",
            "maintenanceStatus" to "Paid (March 2026)",
            "emergencyContact" to "9822001199"
        ),
        mapOf(
            "docId" to "flat_a103",
            "flatNo" to "A-103",
            "ownerName" to "Mr. Amit Deshmukh",
            "phone" to "9850123456",
            "floor" to "1st Floor",
            "vehiclesSummary" to "2 Two-wheelers",
            "vehicleNumbers" to "MH14EF2398",
            "pets" to "None",
            "familyMembers" to 4L,
            "occupancy" to "Tenant Occupied",
            "maintenanceStatus" to "Paid (March 2026)",
            "emergencyContact" to "9850998877"
        ),
        mapOf(
            "docId" to "flat_a104",
            "flatNo" to "A-104",
            "ownerName" to "Mr. Vivek Joshi",
            "phone" to "9765001122",
            "floor" to "1st Floor",
            "vehiclesSummary" to "1 Four-wheeler",
            "vehicleNumbers" to "MH12PQ7712",
            "pets" to "1 Cat",
            "familyMembers" to 2L,
            "occupancy" to "Owner Occupied",
            "maintenanceStatus" to "Paid (March 2026)",
            "emergencyContact" to "9765110022"
        ),
        mapOf(
            "docId" to "flat_a105",
            "flatNo" to "A-105",
            "ownerName" to "Mr. Rajesh Sharma",
            "phone" to "9867012345",
            "floor" to "1st Floor",
            "vehiclesSummary" to "1 Four-wheeler, 1 Two-wheeler",
            "vehicleNumbers" to "MH12RS3344",
            "pets" to "None",
            "familyMembers" to 5L,
            "occupancy" to "Owner Occupied",
            "maintenanceStatus" to "Paid (March 2026)",
            "emergencyContact" to "9867554433"
        ),
        mapOf(
            "docId" to "flat_a106",
            "flatNo" to "A-106",
            "ownerName" to "Mrs. Kavita Patil",
            "phone" to "9890445566",
            "floor" to "1st Floor",
            "vehiclesSummary" to "1 Two-wheeler",
            "vehicleNumbers" to "MH14GH9012",
            "pets" to "None",
            "familyMembers" to 3L,
            "occupancy" to "Owner Occupied",
            "maintenanceStatus" to "Paid (March 2026)",
            "emergencyContact" to "9890112233"
        ),
        mapOf(
            "docId" to "flat_a203",
            "flatNo" to "A-203",
            "ownerName" to "Sandesh Shingankar",
            "phone" to "9876543210",
            "floor" to "2nd Floor",
            "vehiclesSummary" to "1 Four-wheeler",
            "vehicleNumbers" to "MH12AB1234",
            "pets" to "None",
            "familyMembers" to 4L,
            "occupancy" to "Owner Occupied",
            "maintenanceStatus" to "Paid (March 2026)",
            "emergencyContact" to "9845601122"
        )
    )

    val visitors = listOf(
        mapOf(
            "docId" to "vis_rohan",
            "name" to "Rohan Deshmukh",
            "flatNo" to "A-101",
            "vehicleNo" to "MH12TV4410",
            "purpose" to "Parcel Delivery",
            "category" to "Delivery",
            "phone" to "9822011223",
            "notes" to "Amazon box waiting at main gate",
            "status" to "PENDING",
            "timeIn" to "02:35 PM",
            "timeOut" to ""
        ),
        mapOf(
            "docId" to "vis_vikram",
            "name" to "Vikram Pandey",
            "flatNo" to "C-302",
            "vehicleNo" to "MH14DL8821",
            "purpose" to "Food Delivery",
            "category" to "Delivery Boy",
            "phone" to "9886791201",
            "notes" to "Completed delivery",
            "status" to "OUT",
            "timeIn" to "02:10 PM",
            "timeOut" to "02:25 PM"
        ),
        mapOf(
            "docId" to "vis_rajesh",
            "name" to "Rajesh Pawar",
            "flatNo" to "A-105",
            "vehicleNo" to "MH12GN1129",
            "purpose" to "For Mr. Sharma",
            "category" to "Visitor",
            "phone" to "9867012345",
            "notes" to "Family guest",
            "status" to "IN",
            "timeIn" to "01:28 PM",
            "timeOut" to ""
        ),
        mapOf(
            "docId" to "vis_jaya",
            "name" to "Jaya More",
            "flatNo" to "D-203, D-204 & D-205",
            "vehicleNo" to "",
            "purpose" to "Daily Staff",
            "category" to "Maid",
            "phone" to "8671234509",
            "notes" to "Regular morning shift",
            "status" to "OUT",
            "timeIn" to "08:00 AM",
            "timeOut" to "11:40 AM"
        ),
        mapOf(
            "docId" to "vis_sunil",
            "name" to "Sunil Kumar",
            "flatNo" to "B-501",
            "vehicleNo" to "MH14WK3305",
            "purpose" to "Fix switch",
            "category" to "Electrician",
            "phone" to "9810723456",
            "notes" to "Society maintenance call",
            "status" to "OUT",
            "timeIn" to "10:00 AM",
            "timeOut" to "10:55 AM"
        )
    )

    val bills = listOf(
        mapOf(
            "docId" to "bill_jan_2026",
            "flatNo" to "A-101",
            "monthLabel" to "Jan 2026",
            "dueDate" to "01/01/2026",
            "amount" to 2000L,
            "fine" to 0L,
            "status" to "OVERDUE",
            "receiptNo" to ""
        ),
        mapOf(
            "docId" to "bill_feb_2026",
            "flatNo" to "A-101",
            "monthLabel" to "Feb 2026",
            "dueDate" to "01/02/2026",
            "amount" to 2000L,
            "fine" to 0L,
            "status" to "PAID",
            "receiptNo" to "SK-2026-02"
        ),
        mapOf(
            "docId" to "bill_mar_2026",
            "flatNo" to "A-101",
            "monthLabel" to "Mar 2026",
            "dueDate" to "01/03/2026",
            "amount" to 2000L,
            "fine" to 0L,
            "status" to "PAID",
            "receiptNo" to "SK-2026-03"
        )
    )

    val guards = listOf(
        mapOf(
            "docId" to "guard_rakesh",
            "name" to "Rakesh Singh",
            "phone" to "9870843210",
            "agency" to "from Eagle Security",
            "altPhone" to "9883722490",
            "shift" to "Day Shift",
            "status" to "ACTIVE"
        ),
        mapOf(
            "docId" to "guard_ravi",
            "name" to "Ravi Yadav",
            "phone" to "9870663210",
            "agency" to "from Shield Force",
            "altPhone" to "9780672349",
            "shift" to "Night Shift",
            "status" to "ACTIVE"
        ),
        mapOf(
            "docId" to "guard_anand",
            "name" to "Anand Kumar",
            "phone" to "9870378214",
            "agency" to "Self-employed",
            "altPhone" to "9800173456",
            "shift" to "Day Shift",
            "status" to "ACTIVE"
        ),
        mapOf(
            "docId" to "guard_vijay",
            "name" to "Vijay Sharma",
            "phone" to "9870369210",
            "agency" to "from Eagle Security",
            "altPhone" to "9860122496",
            "shift" to "Night Shift",
            "status" to "ACTIVE"
        )
    )

    val notices = listOf(
        mapOf(
            "docId" to "notice_water",
            "title" to "Overhead Water Tank Cleaning",
            "body" to "Cleaning of Wings A & B overhead tanks is scheduled for Sunday from 9:00 AM to 1:00 PM. Please store water in advance.",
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
            "description" to "First floor corridor LED near Lift B has been flickering since yesterday evening.",
            "flatNo" to "A-101",
            "category" to "Electrical",
            "status" to "OPEN"
        ),
        mapOf(
            "docId" to "comp_lift",
            "title" to "Wing C Lift Door Sensor Slow",
            "description" to "Lift door takes several seconds to close on floor 4. Needs technician check.",
            "flatNo" to "C-302",
            "category" to "Elevator",
            "status" to "IN_PROGRESS"
        ),
        mapOf(
            "docId" to "comp_water",
            "title" to "Low Water Pressure in Evening",
            "description" to "Issue resolved after valve replacement on Wing A booster pump.",
            "flatNo" to "A-105",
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
            "flatNo" to "A-101",
            "status" to "PENDING"
        ),
        mapOf(
            "docId" to "book_lawn",
            "amenity" to "Society Garden Lawn",
            "dateLabel" to "10 Jan 2027",
            "timeSlot" to "05:00 PM - 09:00 PM",
            "flatNo" to "A-104",
            "status" to "APPROVED"
        )
    )

    val fines = listOf(
        mapOf(
            "docId" to "fine_parking",
            "flatNo" to "A-101",
            "reason" to "Visitor car parked in fire lane overnight",
            "amount" to 500L,
            "dateLabel" to "15 Dec 2026",
            "status" to "UNPAID"
        ),
        mapOf(
            "docId" to "fine_waste",
            "flatNo" to "A-103",
            "reason" to "Unsegregated dry/wet waste disposal",
            "amount" to 200L,
            "dateLabel" to "04 Dec 2026",
            "status" to "PAID"
        )
    )
}
