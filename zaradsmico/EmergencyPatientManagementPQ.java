import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Scanner;

/**
 * Emergency Patient Management System
 * Data structure used: java.util.PriorityQueue (a binary min-heap internally).
 *
 * Priority rule (defined by the Comparator):
 *   1. Lower triage level = more urgent (1 = Critical ... 5 = Non-urgent)
 *   2. Same level -> the patient who arrived first is treated first (FIFO tie-break)
 *
 * Complexity of PriorityQueue operations:
 *   add / offer   -> O(log n)
 *   poll          -> O(log n)
 *   peek          -> O(1)
 *   remove(Object)-> O(n)   (used when updating a patient's priority)
 */

// ---------------------------------------------------------------------------
// Patient
// ---------------------------------------------------------------------------
class Patient {
    private static int idCounter = 1000;      // auto-generated patient IDs
    private static long arrivalCounter = 0;   // arrival order (used for tie-breaking)

    final int id;
    final String name;
    final int age;
    final String complaint;
    int triageLevel;                          // 1 (most urgent) to 5 (least urgent)
    long arrivalOrder;

    Patient(String name, int age, String complaint, int triageLevel) {
        this.id = ++idCounter;
        this.name = name;
        this.age = age;
        this.complaint = complaint;
        this.triageLevel = triageLevel;
        this.arrivalOrder = ++arrivalCounter;
    }

    static String levelName(int level) {
        switch (level) {
            case 1:  return "Critical (Red)";
            case 2:  return "Emergency (Orange)";
            case 3:  return "Urgent (Yellow)";
            case 4:  return "Semi-urgent (Green)";
            case 5:  return "Non-urgent (Blue)";
            default: return "Unknown";
        }
    }

    @Override
    public String toString() {
        return String.format("ID: %d | %-15s | Age: %-3d | %-20s | %s",
                id, name, age, complaint, levelName(triageLevel));
    }
}

// ---------------------------------------------------------------------------
// Main: menu-driven console application
// ---------------------------------------------------------------------------
public class EmergencyPatientManagementPQ {

    private static final Scanner sc = new Scanner(System.in);

    // Comparator: lower triage level first; if equal, earlier arrival first
    private static final PriorityQueue<Patient> queue = new PriorityQueue<>(
            Comparator.comparingInt((Patient p) -> p.triageLevel)
                      .thenComparingLong(p -> p.arrivalOrder));

    public static void main(String[] args) {
        System.out.println("=======================================");
        System.out.println("   EMERGENCY PATIENT MANAGEMENT SYSTEM ");
        System.out.println("   (Priority Queue - java.util)        ");
        System.out.println("=======================================");

        int choice;
        do {
            printMenu();
            System.out.print("Enter your choice: ");
            while (!sc.hasNextInt()) {
                sc.nextLine();                       // discard the invalid text
                System.out.print("Invalid input. Enter a number: ");
            }
            choice = sc.nextInt();
            sc.nextLine();                           // consume leftover newline
            switch (choice) {
                case 1: addPatient();            break;
                case 2: treatNextPatient();      break;
                case 3: viewNextPatient();       break;
                case 4: displayWaitingList();    break;
                case 5: updatePatientPriority(); break;
                case 6: System.out.println("Patients waiting: " + queue.size()); break;
                case 0: System.out.println("Exiting system. Stay safe!"); break;
                default: System.out.println("Invalid choice. Try again.");
            }
        } while (choice != 0);
    }

    private static void printMenu() {
        System.out.println("\n------------------ MENU ------------------");
        System.out.println("1. Register new patient");
        System.out.println("2. Treat next patient (highest priority)");
        System.out.println("3. View next patient");
        System.out.println("4. Display all waiting patients (in priority order)");
        System.out.println("5. Update a patient's triage level");
        System.out.println("6. Count of waiting patients");
        System.out.println("0. Exit");
        System.out.println("------------------------------------------");
    }

    private static void printTriageGuide() {
        System.out.println("Triage levels:");
        System.out.println("  1 - Critical      (e.g., cardiac arrest, severe bleeding)");
        System.out.println("  2 - Emergency     (e.g., stroke symptoms, major fracture)");
        System.out.println("  3 - Urgent        (e.g., high fever, deep cut)");
        System.out.println("  4 - Semi-urgent   (e.g., minor fracture, vomiting)");
        System.out.println("  5 - Non-urgent    (e.g., cold, minor rash)");
    }

    private static void addPatient() {
        // Each field is re-asked on its own until valid, so earlier answers are kept.
        String name = readNonEmptyText("Patient name: ");

        int age;
        while (true) {
            System.out.print("Age (1-120): ");
            if (sc.hasNextInt()) {
                age = sc.nextInt();
                sc.nextLine();
                if (age >= 1 && age <= 120) break;
            } else {
                sc.nextLine();
            }
            System.out.println("Invalid age. Please enter a number between 1 and 120.");
        }

        String complaint = readNonEmptyText("Complaint / condition: ");

        printTriageGuide();
        int level;
        while (true) {
            System.out.print("Triage level (1-5): ");
            if (sc.hasNextInt()) {
                level = sc.nextInt();
                sc.nextLine();
                if (level >= 1 && level <= 5) break;
            } else {
                sc.nextLine();
            }
            System.out.println("Invalid level. Please enter a number between 1 and 5.");
        }

        Patient p = new Patient(name, age, complaint, level);
        queue.offer(p);
        System.out.println("Patient registered -> " + p);
    }

    private static void treatNextPatient() {
        Patient p = queue.poll();   // removes and returns the head (most urgent)
        if (p == null) {
            System.out.println("No patients waiting.");
        } else {
            System.out.println("Now treating -> " + p);
        }
    }

    private static void viewNextPatient() {
        Patient p = queue.peek();   // looks at the head without removing
        if (p == null) {
            System.out.println("No patients waiting.");
        } else {
            System.out.println("Next patient -> " + p);
        }
    }

    private static void displayWaitingList() {
        if (queue.isEmpty()) {
            System.out.println("No patients waiting.");
            return;
        }
        System.out.println("\n--- Waiting list (treatment order) ---");

        // Iterating a PriorityQueue does NOT give sorted order,
        // so we copy it and poll from the copy.
        PriorityQueue<Patient> copy = new PriorityQueue<>(queue);
        int pos = 1;
        while (!copy.isEmpty()) {
            System.out.println(pos++ + ". " + copy.poll());
        }
    }

    private static void updatePatientPriority() {
        if (queue.isEmpty()) {
            System.out.println("No patients waiting.");
            return;
        }
        int id;
        while (true) {
            System.out.print("Enter patient ID: ");
            if (sc.hasNextInt()) {
                id = sc.nextInt();
                sc.nextLine();
                break;
            }
            sc.nextLine();
            System.out.println("Invalid input. Please enter a number.");
        }

        Patient target = null;
        for (Patient p : queue) {
            if (p.id == id) {
                target = p;
                break;
            }
        }
        if (target == null) {
            System.out.println("Patient with ID " + id + " not found.");
            return;
        }

        printTriageGuide();
        int level;
        while (true) {
            System.out.print("New triage level (1-5): ");
            if (sc.hasNextInt()) {
                level = sc.nextInt();
                sc.nextLine();
                if (level >= 1 && level <= 5) break;
            } else {
                sc.nextLine();
            }
            System.out.println("Invalid level. Please enter a number between 1 and 5.");
        }

        // Changing a field of an element already inside a PriorityQueue does not
        // reorder it, so: remove -> modify -> add back.
        queue.remove(target);
        target.triageLevel = level;
        queue.offer(target);
        System.out.println("Priority updated -> " + target);
    }

    /** Keeps asking until the user types a non-empty line. */
    private static String readNonEmptyText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String text = sc.nextLine().trim();
            if (!text.isEmpty()) return text;
            System.out.println("This field cannot be empty. Please try again.");
        }
    }
}
