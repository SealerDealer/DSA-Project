import java.util.Scanner;

// DRC2163 Data Structure & Algorithms - Mini Project
// Device Repair and Service Manager

// Customer details
class CustomerNode {
    int customerId;
    String name, phone, email;

    CustomerNode(int customerId, String name, String phone, String email) {
        this.customerId = customerId;
        this.name = name;
        this.phone = phone;
        this.email = email;
    }
}

// Device details
class DeviceNode {
    int deviceId;
    String type, brand, model, serialNo;

    DeviceNode(int deviceId, String type, String brand, String model, String serialNo) {
        this.deviceId = deviceId;
        this.type = type;
        this.brand = brand;
        this.model = model;
        this.serialNo = serialNo;
    }
}

// Repair job node for the main linked list
class RepairNode {
    int jobID;
    double cost;
    String technician, problem, dateReceived, status;
    CustomerNode customer;
    DeviceNode device;
    RepairNode next;

    RepairNode(int jobID, String problem, String technician, String dateReceived,
               double cost, CustomerNode customer, DeviceNode device) {
        this.jobID = jobID;
        this.problem = problem;
        this.technician = technician;
        this.dateReceived = dateReceived;
        this.cost = cost;
        this.customer = customer;
        this.device = device;
        this.status = "Waiting"; // default status for new jobs
        this.next = null;
    }
}

// Linked list to store all repair jobs
class RepairList {
    RepairNode head;

    // Add job to the end of the list
    void addJob(RepairNode r) {
        if (head == null) {
            head = r;
            return;
        }
        RepairNode current = head;
        while (current.next != null) {
            current = current.next;
        }
        current.next = r;
    }

    void printRow(RepairNode r) {
        System.out.printf("| %-6d | %-12s | %-18s | %-16s | %-10s | %8.2f | %-9s |%n",
                r.jobID, r.customer.name,
                r.device.brand + " " + r.device.model,
                r.problem, r.technician, r.cost, r.status);
    }

    void printHeader() {
        System.out.println("+--------+--------------+--------------------+------------------+------------+----------+-----------+");
        System.out.printf("| %-6s | %-12s | %-18s | %-16s | %-10s | %-8s | %-9s |%n",
                "Job ID", "Customer", "Device", "Problem", "Technician", "Cost RM", "Status");
        System.out.println("+--------+--------------+--------------------+------------------+------------+----------+-----------+");
    }

    void printFooter() {
        System.out.println("+--------+--------------+--------------------+------------------+------------+----------+-----------+");
    }

    // Show all jobs
    void display() {
        if (head == null) {
            System.out.println("No jobs yet.");
            return;
        }
        printHeader();
        for (RepairNode r = head; r != null; r = r.next) {
            printRow(r);
        }
        printFooter();
    }

    // Find a job by ID
    RepairNode search(int jobID) {
        for (RepairNode r = head; r != null; r = r.next) {
            if (r.jobID == jobID)
                return r;
        }
        return null;
    }

    // Find all jobs under a customer's name
    int searchByName(String name) {
        int found = 0;
        for (RepairNode r = head; r != null; r = r.next) {
            if (r.customer.name.equalsIgnoreCase(name)) {
                if (found == 0)
                    printHeader();
                printRow(r);
                found++;
            }
        }
        if (found > 0)
            printFooter();
        return found;
    }

    // Update text fields (1: tech, 3: problem, 4: phone, 5: email)
    boolean updateText(int jobID, int field, String value) {
        RepairNode r = search(jobID);
        if (r == null)
            return false;
        if (field == 1)
            r.technician = value;
        else if (field == 3)
            r.problem = value;
        else if (field == 4)
            r.customer.phone = value;
        else if (field == 5)
            r.customer.email = value;
        else
            return false;
        return true;
    }

    boolean updateCost(int jobID, double cost) {
        RepairNode r = search(jobID);
        if (r == null)
            return false;
        r.cost = cost;
        return true;
    }

    // Delete a job by ID
    boolean deleteJob(int jobID) {
        if (head == null)
            return false;

        if (head.jobID == jobID) {
            head = head.next;
            return true;
        }
        RepairNode current = head;
        while (current.next != null) {
            if (current.next.jobID == jobID) {
                current.next = current.next.next;
                return true;
            }
            current = current.next;
        }
        return false;
    }

    // Bubble sort a copy of the list (1: ID, 2: name, 3: cost)
    void sort(int choice) {
        int n = 0;
        for (RepairNode r = head; r != null; r = r.next)
            n++;
        if (n == 0) {
            System.out.println("No jobs to sort.");
            return;
        }

        // Copy to array so we don't mess up the original list order
        RepairNode[] arr = new RepairNode[n];
        int i = 0;
        for (RepairNode r = head; r != null; r = r.next)
            arr[i++] = r;

        for (int pass = 0; pass < n - 1; pass++) {
            for (int j = 0; j < n - pass - 1; j++) {
                if (shouldSwap(arr[j], arr[j + 1], choice)) {
                    RepairNode temp = arr[j];
                    arr[j] = arr[j + 1];
                    arr[j + 1] = temp;
                }
            }
        }

        printHeader();
        for (RepairNode r : arr)
            printRow(r);
        printFooter();
    }

    boolean shouldSwap(RepairNode a, RepairNode b, int choice) {
        if (choice == 1)
            return a.jobID > b.jobID;
        if (choice == 2)
            return a.customer.name.compareToIgnoreCase(b.customer.name) > 0;
        return a.cost > b.cost;
    }
}

// Wrapper node for queue and stack so we don't overwrite RepairNode.next
class LinkNode {
    RepairNode job;
    LinkNode next;

    LinkNode(RepairNode job) {
        this.job = job;
        this.next = null;
    }
}

// Queue for waiting jobs (FIFO)
class RepairQueue {
    LinkNode front, rear;

    void enqueue(RepairNode r) {
        LinkNode n = new LinkNode(r);
        if (rear == null) {
            front = rear = n;
            return;
        }
        rear.next = n;
        rear = n;
    }

    RepairNode dequeue() {
        if (front == null)
            return null;
        RepairNode r = front.job;
        front = front.next;
        if (front == null)
            rear = null;
        return r;
    }

    void display() {
        if (front == null) {
            System.out.println("No jobs waiting.");
            return;
        }
        int pos = 1;
        for (LinkNode n = front; n != null; n = n.next) {
            System.out.println(pos++ + ". Job " + n.job.jobID + " | "
                    + n.job.customer.name + " | " + n.job.problem);
        }
    }

    // Remove job from queue if deleted from main list
    void remove(int jobID) {
        LinkNode prev = null;
        for (LinkNode n = front; n != null; prev = n, n = n.next) {
            if (n.job.jobID == jobID) {
                if (prev == null)
                    front = n.next;
                else
                    prev.next = n.next;
                if (n == rear)
                    rear = prev;
                return;
            }
        }
    }
}

// Stack for completed jobs (LIFO)
class RepairStack {
    LinkNode top;

    void push(RepairNode r) {
        LinkNode n = new LinkNode(r);
        n.next = top;
        top = n;
    }

    RepairNode pop() {
        if (top == null)
            return null;
        RepairNode r = top.job;
        top = top.next;
        return r;
    }

    void display() {
        if (top == null) {
            System.out.println("No completed jobs.");
            return;
        }
        for (LinkNode n = top; n != null; n = n.next) {
            System.out.println("Job " + n.job.jobID + " | "
                    + n.job.customer.name + " | " + n.job.problem);
        }
    }

    // Remove job from stack if deleted from main list
    void remove(int jobID) {
        LinkNode prev = null;
        for (LinkNode n = top; n != null; prev = n, n = n.next) {
            if (n.job.jobID == jobID) {
                if (prev == null)
                    top = n.next;
                else
                    prev.next = n.next;
                return;
            }
        }
    }
}

public class DeviceRepairManager {
    static Scanner sc = new Scanner(System.in);
    static RepairList list = new RepairList();
    static RepairQueue queue = new RepairQueue();
    static RepairStack stack = new RepairStack();

    // Input helpers to prevent crashes on bad input
    static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!sc.hasNextLine()) {
                System.out.println("\nNo more input. Goodbye!");
                System.exit(0);
            }
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a whole number.");
            }
        }
    }

    static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!sc.hasNextLine()) {
                System.out.println("\nNo more input. Goodbye!");
                System.exit(0);
            }
            try {
                double v = Double.parseDouble(sc.nextLine().trim());
                if (v < 0) {
                    System.out.println("  Cost cannot be negative.");
                    continue;
                }
                return v;
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a number (e.g. 150.00).");
            }
        }
    }

    static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!sc.hasNextLine()) {
                System.out.println("\nNo more input. Goodbye!");
                System.exit(0);
            }
            String s = sc.nextLine().trim();
            if (!s.isEmpty())
                return s;
            System.out.println("  This cannot be empty.");
        }
    }

    // Dummy data for testing
    static void loadSampleData() {
        CustomerNode c1 = new CustomerNode(1, "Ali", "012-3281278", "ali@gmail.com");
        DeviceNode d1 = new DeviceNode(101, "Laptop", "Acer", "Aspire 5", "SN12345");
        CustomerNode c2 = new CustomerNode(2, "Budi", "013-1112222", "budi@gmail.com");
        DeviceNode d2 = new DeviceNode(102, "Phone", "Samsung", "Galaxy S23", "SN67890");
        CustomerNode c3 = new CustomerNode(3, "Citra", "014-5556666", "citra@gmail.com");
        DeviceNode d3 = new DeviceNode(103, "Tablet", "Apple", "iPad 9", "SN24680");

        RepairNode j1 = new RepairNode(1001, "No power", "Siti", "16/12/2026", 150.00, c1, d1);
        RepairNode j2 = new RepairNode(1002, "Cracked screen", "Amir", "16/12/2026", 250.00, c2, d2);
        RepairNode j3 = new RepairNode(1003, "Battery drain", "Siti", "17/12/2026", 90.00, c3, d3);

        list.addJob(j1);
        list.addJob(j2);
        list.addJob(j3);
        queue.enqueue(j1);
        queue.enqueue(j2);
        queue.enqueue(j3);
    }

    static void addNewJob() {
        System.out.println("\n--- ADD NEW REPAIR JOB ---");
        int jobID = readInt("Job ID: ");
        if (list.search(jobID) != null) {
            System.out.println("Job ID already exists.");
            return;
        }
        System.out.println("Customer details:");
        int cid = readInt("  Customer ID: ");
        String name = readText("  Name: ");
        String phone = readText("  Phone: ");
        String email = readText("  Email: ");
        System.out.println("Device details:");
        int did = readInt("  Device ID: ");
        String type = readText("  Type (Laptop/Phone/...): ");
        String brand = readText("  Brand: ");
        String model = readText("  Model: ");
        String serial = readText("  Serial no.: ");
        System.out.println("Job details:");
        String problem = readText("  Problem: ");
        String tech = readText("  Technician: ");
        String date = readText("  Date received (dd/mm/yyyy): ");
        double cost = readDouble("  Estimated cost (RM): ");

        CustomerNode c = new CustomerNode(cid, name, phone, email);
        DeviceNode d = new DeviceNode(did, type, brand, model, serial);
        RepairNode job = new RepairNode(jobID, problem, tech, date, cost, c, d);

        list.addJob(job);
        queue.enqueue(job);
        System.out.println("Job " + jobID + " added and placed in the waiting queue.");
    }

    static void updateExistingJob() {
        System.out.println("\n--- UPDATE JOB ---");
        int jobID = readInt("Job ID to update: ");
        if (list.search(jobID) == null) {
            System.out.println("Job not found.");
            return;
        }
        System.out.println("1. Technician");
        System.out.println("2. Cost");
        System.out.println("3. Problem");
        System.out.println("4. Customer phone");
        System.out.println("5. Customer email");
        int field = readInt("Field to update: ");
        if (field < 1 || field > 5) {
            System.out.println("Invalid choice.");
            return;
        }
        if (field == 2)
            list.updateCost(jobID, readDouble("New cost (RM): "));
        else
            list.updateText(jobID, field, readText("New value: "));
        System.out.println("Job " + jobID + " updated.");
    }

    static void deleteExistingJob() {
        System.out.println("\n--- DELETE JOB ---");
        int jobID = readInt("Job ID to delete: ");
        if (list.deleteJob(jobID)) {
            queue.remove(jobID);
            stack.remove(jobID);
            System.out.println("Job " + jobID + " deleted.");
        } else {
            System.out.println("Job not found.");
        }
    }

    // Complete the next job in the queue and move it to the stack
    static void processNextJob() {
        RepairNode job = queue.dequeue();
        if (job == null) {
            System.out.println("No jobs waiting.");
            return;
        }
        job.status = "Completed";
        stack.push(job);
        System.out.println("Job " + job.jobID + " (" + job.customer.name + ", "
                + job.device.brand + " " + job.device.model + ") is completed.");
    }

    // Undo the last completed job and put it back in the queue
    static void reopenLastJob() {
        RepairNode job = stack.pop();
        if (job == null) {
            System.out.println("No completed jobs to reopen.");
            return;
        }
        job.status = "Waiting";
        queue.enqueue(job);
        System.out.println("Job " + job.jobID + " reopened and sent back to the queue.");
    }

    static void searchJob() {
        System.out.println("\n--- SEARCH ---");
        System.out.println("1. By Job ID");
        System.out.println("2. By Customer name");
        int choice = readInt("Choice: ");
        if (choice == 1) {
            int id = readInt("Job ID: ");
            RepairNode r = list.search(id);
            if (r == null) {
                System.out.println("Job not found.");
            } else {
                list.printHeader();
                list.printRow(r);
                list.printFooter();
                System.out.println("Customer ID    : " + r.customer.customerId);
                System.out.println("Customer phone : " + r.customer.phone);
                System.out.println("Customer email : " + r.customer.email);
                System.out.println("Device ID      : " + r.device.deviceId);
                System.out.println("Device type    : " + r.device.type);
                System.out.println("Device serial  : " + r.device.serialNo);
                System.out.println("Date received  : " + r.dateReceived);
            }
        } else if (choice == 2) {
            String name = readText("Customer name: ");
            if (list.searchByName(name) == 0)
                System.out.println("No job found for that customer.");
        } else {
            System.out.println("Invalid choice.");
        }
    }

    static void sortAndView() {
        System.out.println("\n--- SORT & VIEW ---");
        System.out.println("Sort by:");
        System.out.println("1. Job ID");
        System.out.println("2. Customer name");
        System.out.println("3. Cost");
        int choice = readInt("Choice: ");
        if (choice < 1 || choice > 3) {
            System.out.println("Invalid choice.");
            return;
        }
        list.sort(choice);
    }

    static void showMenu() {
        System.out.println("\n==========================================");
        System.out.println("     DEVICE REPAIR AND SERVICE MANAGER");
        System.out.println("==========================================");
        System.out.println(" 1. Add new job");
        System.out.println(" 2. View all jobs");
        System.out.println(" 3. Update job");
        System.out.println(" 4. Delete job");
        System.out.println(" 5. Process next job (Queue)");
        System.out.println(" 6. Reopen last completed job (Stack)");
        System.out.println(" 7. View waiting queue");
        System.out.println(" 8. View completed jobs");
        System.out.println(" 9. Search job");
        System.out.println("10. Sort and view jobs");
        System.out.println(" 0. Exit");
        System.out.println("------------------------------------------");
    }

    public static void main(String[] args) {
        loadSampleData();
        int choice;
        do {
            showMenu();
            choice = readInt("Enter choice: ");

            switch (choice) {
                case 1:  addNewJob(); break;
                case 2:  System.out.println(); list.display(); break;
                case 3:  updateExistingJob(); break;
                case 4:  deleteExistingJob(); break;
                case 5:  processNextJob(); break;
                case 6:  reopenLastJob(); break;
                case 7:  System.out.println("\n--- WAITING QUEUE ---"); queue.display(); break;
                case 8:  System.out.println("\n--- COMPLETED JOBS (latest first) ---"); stack.display(); break;
                case 9:  searchJob(); break;
                case 10: sortAndView(); break;
                case 0:  System.out.println("Goodbye!"); break;
                default: System.out.println("Invalid choice. Please pick 0-10.");
            }
        } while (choice != 0);
    }
}
