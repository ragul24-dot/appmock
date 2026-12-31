package com.findora.app.data.db;

import android.content.Context;

import androidx.annotation.NonNull;

import com.findora.app.model.ItemReport;
import com.findora.app.model.Notification;
import com.findora.app.model.User;

import java.util.concurrent.TimeUnit;

/**
 * Seeds sample users, lost/found reports, and notifications into SQLite once.
 */
public final class DemoDataSeeder {

    public static final String DEMO_USER_ID = "user_demo_alex";
    public static final String DEMO_EMAIL = "alex@findora.app";
    public static final String DEMO_PASSWORD = "password123";

    private static final String USER_PRIYA_ID = "user_demo_priya";
    private static final String USER_JORDAN_ID = "user_demo_jordan";

    private DemoDataSeeder() {
    }

    /**
     * Inserts sample data only if the demo account is not yet present.
     * Call from a background thread to avoid blocking the main UI thread.
     */
    public static void seedIfNeeded(@NonNull Context context) {
        FindoraDao dao = new FindoraDao(context);
        if (dao.getUserByEmail(DEMO_EMAIL) != null) {
            return;
        }

        long now = System.currentTimeMillis();

        // Sample users
        User alex = new User(
                DEMO_USER_ID,
                "Alex Morgan",
                DEMO_EMAIL,
                "+1 555-0101",
                "",
                "North Campus",
                User.ROLE_USER,
                now - TimeUnit.DAYS.toMillis(30),
                true
        );
        User priya = new User(
                USER_PRIYA_ID,
                "Priya Nair",
                "priya@findora.app",
                "+1 555-0102",
                "",
                "Library District",
                User.ROLE_USER,
                now - TimeUnit.DAYS.toMillis(21),
                true
        );
        User jordan = new User(
                USER_JORDAN_ID,
                "Jordan Lee",
                "jordan@findora.app",
                "+1 555-0103",
                "",
                "Central Plaza",
                User.ROLE_USER,
                now - TimeUnit.DAYS.toMillis(14),
                false
        );

        dao.insertUser(alex, DEMO_PASSWORD);
        dao.insertUser(priya, DEMO_PASSWORD);
        dao.insertUser(jordan, DEMO_PASSWORD);

        // Sample lost items
        ItemReport lostWallet = new ItemReport(
                "lost_001", DEMO_USER_ID, alex.getFullName(), alex.getPhoneNumber(),
                "Black Leather Wallet",
                "Slim bi-fold wallet containing a library card and bus pass.",
                ItemReport.TYPE_LOST, ItemReport.STATUS_OPEN,
                "cat_documents", "ID & Documents", "Central Library - 2nd Floor",
                11.0168, 76.9558, "",
                now - TimeUnit.HOURS.toMillis(5),
                now - TimeUnit.HOURS.toMillis(4),
                now - TimeUnit.HOURS.toMillis(4),
                "Coffee treat as thanks"
        );
        lostWallet.setContactVisible(true);
        dao.insertItemReport(lostWallet);

        dao.insertItemReport(new ItemReport(
                "lost_002", USER_PRIYA_ID, priya.getFullName(), priya.getPhoneNumber(),
                "Silver Wireless Earbuds",
                "White charging case with a small light-blue silicone sticker.",
                ItemReport.TYPE_LOST, ItemReport.STATUS_OPEN,
                "cat_electronics", "Electronics", "Campus Coffee Lounge",
                11.0172, 76.9564, "",
                now - TimeUnit.HOURS.toMillis(10),
                now - TimeUnit.HOURS.toMillis(9),
                now - TimeUnit.HOURS.toMillis(9),
                ""
        ));

        dao.insertItemReport(new ItemReport(
                "lost_003", USER_JORDAN_ID, jordan.getFullName(), jordan.getPhoneNumber(),
                "Hostel Room Keys",
                "Set of 3 brass keys on a purple braided lanyard.",
                ItemReport.TYPE_LOST, ItemReport.STATUS_OPEN,
                "cat_keys", "Keys", "Block B Parking Lot",
                11.0159, 76.9549, "",
                now - TimeUnit.DAYS.toMillis(1),
                now - TimeUnit.HOURS.toMillis(20),
                now - TimeUnit.HOURS.toMillis(20),
                ""
        ));

        dao.insertItemReport(new ItemReport(
                "lost_004", DEMO_USER_ID, alex.getFullName(), alex.getPhoneNumber(),
                "Navy Canvas Backpack",
                "Contains notebooks, a charger, and a steel water bottle.",
                ItemReport.TYPE_LOST, ItemReport.STATUS_CLAIMED,
                "cat_bags", "Bags & Accessories", "Sports Complex Bleachers",
                11.0180, 76.9571, "",
                now - TimeUnit.DAYS.toMillis(2),
                now - TimeUnit.DAYS.toMillis(2),
                now - TimeUnit.HOURS.toMillis(6),
                ""
        ));

        dao.insertItemReport(new ItemReport(
                "lost_005", USER_PRIYA_ID, priya.getFullName(), priya.getPhoneNumber(),
                "Applied Physics Textbook",
                "Blue hardcover edition with yellow sticky tabs inside chapter 4.",
                ItemReport.TYPE_LOST, ItemReport.STATUS_OPEN,
                "cat_books", "Books & Notes", "Auditorium Hall",
                11.0161, 76.9560, "",
                now - TimeUnit.DAYS.toMillis(3),
                now - TimeUnit.DAYS.toMillis(3),
                now - TimeUnit.DAYS.toMillis(3),
                ""
        ));

        // Sample found items
        ItemReport foundWallet = new ItemReport(
                "found_001", USER_PRIYA_ID, priya.getFullName(), priya.getPhoneNumber(),
                "Dark Wallet near Study Desk",
                "Found a dark bi-fold wallet on table 12; handed to library desk.",
                ItemReport.TYPE_FOUND, ItemReport.STATUS_OPEN,
                "cat_documents", "ID & Documents", "Central Library Entrance",
                11.0169, 76.9559, "",
                now - TimeUnit.HOURS.toMillis(3),
                now - TimeUnit.HOURS.toMillis(2),
                now - TimeUnit.HOURS.toMillis(2),
                ""
        );
        foundWallet.setContactVisible(true);
        dao.insertItemReport(foundWallet);

        dao.insertItemReport(new ItemReport(
                "found_002", USER_JORDAN_ID, jordan.getFullName(), jordan.getPhoneNumber(),
                "White Earbuds Case",
                "Charging case picked up beside the window seating area.",
                ItemReport.TYPE_FOUND, ItemReport.STATUS_OPEN,
                "cat_electronics", "Electronics", "Bus Stop Gate 2",
                11.0155, 76.9552, "",
                now - TimeUnit.HOURS.toMillis(7),
                now - TimeUnit.HOURS.toMillis(6),
                now - TimeUnit.HOURS.toMillis(6),
                ""
        ));

        dao.insertItemReport(new ItemReport(
                "found_003", DEMO_USER_ID, alex.getFullName(), alex.getPhoneNumber(),
                "Silver Keyring with Two Keys",
                "Found near the cafeteria billing counter.",
                ItemReport.TYPE_FOUND, ItemReport.STATUS_OPEN,
                "cat_keys", "Keys", "Main Cafeteria",
                11.0174, 76.9566, "",
                now - TimeUnit.DAYS.toMillis(1),
                now - TimeUnit.HOURS.toMillis(18),
                now - TimeUnit.HOURS.toMillis(18),
                ""
        ));

        dao.insertItemReport(new ItemReport(
                "found_004", USER_PRIYA_ID, priya.getFullName(), priya.getPhoneNumber(),
                "Student ID Card",
                "ID card kept safely with the Science Block reception desk.",
                ItemReport.TYPE_FOUND, ItemReport.STATUS_RESOLVED,
                "cat_documents", "ID & Documents", "Science Block Lobby",
                11.0164, 76.9547, "",
                now - TimeUnit.DAYS.toMillis(2),
                now - TimeUnit.DAYS.toMillis(2),
                now - TimeUnit.DAYS.toMillis(1),
                ""
        ));

        dao.insertItemReport(new ItemReport(
                "found_005", USER_JORDAN_ID, jordan.getFullName(), jordan.getPhoneNumber(),
                "Compact Black Umbrella",
                "Foldable umbrella with curved handle left on bench 4.",
                ItemReport.TYPE_FOUND, ItemReport.STATUS_OPEN,
                "cat_bags", "Bags & Accessories", "Engineering Corridor",
                11.0178, 76.9550, "",
                now - TimeUnit.DAYS.toMillis(4),
                now - TimeUnit.DAYS.toMillis(4),
                now - TimeUnit.DAYS.toMillis(4),
                ""
        ));

        // Sample notifications for demo user Alex
        dao.insertNotification(new Notification(
                "notif_001", DEMO_USER_ID, "found_001",
                "Possible Match Found",
                "A dark wallet was reported near Central Library Entrance.",
                Notification.TYPE_MATCH, false,
                now - TimeUnit.MINUTES.toMillis(45)
        ));
        dao.insertNotification(new Notification(
                "notif_002", DEMO_USER_ID, "lost_004",
                "Claim Update",
                "Your Navy Canvas Backpack report status changed to CLAIMED.",
                Notification.TYPE_CLAIM, false,
                now - TimeUnit.HOURS.toMillis(6)
        ));
        dao.insertNotification(new Notification(
                "notif_003", DEMO_USER_ID, "found_003",
                "Report Published",
                "Your found report for Silver Keyring is now live.",
                Notification.TYPE_STATUS_UPDATE, true,
                now - TimeUnit.HOURS.toMillis(18)
        ));
        dao.insertNotification(new Notification(
                "notif_004", DEMO_USER_ID, "",
                "Welcome to Findora",
                "Demo data is loaded. Explore lost & found items near your area.",
                Notification.TYPE_SYSTEM, true,
                now - TimeUnit.DAYS.toMillis(1)
        ));
    }
}
