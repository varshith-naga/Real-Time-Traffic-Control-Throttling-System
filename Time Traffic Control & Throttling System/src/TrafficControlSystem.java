import java.util.*;

class RateLimiter {

    private int maxRequests;          
    private int timeWindowSeconds;    
    private HashMap<String, Queue<Long>> userRequests; 

    public RateLimiter(int maxRequests, int timeWindowSeconds) {
        this.maxRequests = maxRequests;
        this.timeWindowSeconds = timeWindowSeconds;
        this.userRequests = new HashMap<>();
    }

    public boolean allowRequest(String userId) {
        long currentTime = System.currentTimeMillis();
        userRequests.putIfAbsent(userId, new LinkedList<>());
        Queue<Long> requests = userRequests.get(userId);

       
        while (!requests.isEmpty() && currentTime - requests.peek() > timeWindowSeconds * 1000) {
            requests.poll();
        }

        if (requests.size() < maxRequests) {
            requests.add(currentTime);
            return true;
        } else {
            return false;
        }
    }


    public void showUserRequests() {
        System.out.println("\n=== Current Request States ===");
        for (Map.Entry<String, Queue<Long>> entry : userRequests.entrySet()) {
            System.out.print("User " + entry.getKey() + ": ");
            List<Long> times = new ArrayList<>(entry.getValue());
            for (Long t : times) {
                System.out.print((t / 1000) + "s ");
            }
            System.out.println();
        }
        System.out.println("=============================");
    }
}

public class TrafficControlSystem {
    public static void main(String[] args) throws InterruptedException {
        Scanner sc = new Scanner(System.in);

        System.out.println("=== Real-Time Traffic Control & Throttling System ===");
        System.out.print("Enter max requests per user: ");
        int maxRequests = sc.nextInt();
        System.out.print("Enter time window (seconds): ");
        int window = sc.nextInt();
        sc.nextLine(); 

        RateLimiter limiter = new RateLimiter(maxRequests, window);

        boolean running = true;

        while (running) {
            System.out.println("\n1. Send Request");
            System.out.println("2. Show All User Requests");
            System.out.println("3. Exit");
            System.out.print("Choose option: ");
            int choice = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (choice) {
                case 1:
                    System.out.print("Enter User ID: ");
                    String userId = sc.nextLine();

                    if (limiter.allowRequest(userId)) {
                        System.out.println("Request Allowed for User " + userId);
                    } else {
                        System.out.println("Request Blocked for User " + userId + " (Rate Limit Exceeded!)");
                    }
                    break;

                case 2:
                    limiter.showUserRequests();
                    break;

                case 3:
                    running = false;
                    break;

                default:
                    System.out.println("Invalid Option! Try again.");
            }
        }

        sc.close();
        System.out.println("Exiting System. Goodbye!");
    }
}

