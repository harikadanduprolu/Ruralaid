package com.ruralaid.console;

import com.ruralaid.dao.RequestDAO;
import com.ruralaid.dao.ResourceDAO;
import com.ruralaid.dao.UserDAO;
import com.ruralaid.exception.InvalidInputException;
import com.ruralaid.exception.ResourceNotAvailableException;
import com.ruralaid.model.Admin;
import com.ruralaid.model.Beneficiary;
import com.ruralaid.model.RequestStatus;
import com.ruralaid.model.Resource;
import com.ruralaid.model.ResourceRequest;
import com.ruralaid.model.User;
import com.ruralaid.model.UserRole;
import com.ruralaid.model.Volunteer;
import com.ruralaid.service.RequestService;
import com.ruralaid.service.ResourceService;
import com.ruralaid.service.UserService;
import com.ruralaid.util.DBConnection;
import com.ruralaid.util.InputValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class RuralAidApplication {
    private static final Logger LOGGER = LoggerFactory.getLogger(RuralAidApplication.class);

    private final Scanner scanner = new Scanner(System.in);
    private final UserService userService;
    private final ResourceService resourceService;
    private final RequestService requestService;

    public RuralAidApplication() {
        DataSource dataSource = DBConnection.getDataSource();
        UserDAO userDAO = new UserDAO(dataSource);
        ResourceDAO resourceDAO = new ResourceDAO(dataSource);
        RequestDAO requestDAO = new RequestDAO(dataSource);
        this.userService = new UserService(userDAO);
        this.resourceService = new ResourceService(resourceDAO);
        this.requestService = new RequestService(requestDAO, resourceDAO, dataSource);
    }

    public static void main(String[] args) {
        new RuralAidApplication().run();
    }

    private void run() {
        System.out.println("=== Rural Aid Resource Management ===");
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("Select role: 1) Admin 2) Volunteer 3) Beneficiary 0) Exit");
            int choice = readInt("Choice");
            try {
                switch (choice) {
                    case 1 -> adminMenu();
                    case 2 -> volunteerMenu();
                    case 3 -> beneficiaryMenu();
                    case 0 -> running = false;
                    default -> System.out.println("Invalid choice");
                }
            } catch (InvalidInputException | ResourceNotAvailableException ex) {
                System.out.println("Validation: " + ex.getMessage());
            } catch (Exception ex) {
                System.out.println("Operation failed: " + ex.getMessage());
                LOGGER.error("Unexpected error", ex);
            }
        }
        System.out.println("Goodbye");
    }

    private void adminMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("Admin Menu: 1) List resources 2) Create resource 3) Approve request 4) Reject request 5) List requests 0) Back");
            int choice = readInt("Choice");
            switch (choice) {
                case 1 -> listResources();
                case 2 -> createResource();
                case 3 -> approveRequest();
                case 4 -> rejectRequest();
                case 5 -> listRequests();
                case 0 -> back = true;
                default -> System.out.println("Invalid choice");
            }
        }
    }

    private void volunteerMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("Volunteer Menu: 1) List resources 2) Submit request 3) List my requests 0) Back");
            int choice = readInt("Choice");
            switch (choice) {
                case 1 -> listResources();
                case 2 -> submitRequest(UserRole.VOLUNTEER);
                case 3 -> listRequests();
                case 0 -> back = true;
                default -> System.out.println("Invalid choice");
            }
        }
    }

    private void beneficiaryMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("Beneficiary Menu: 1) List resources 2) Submit request 3) List my requests 0) Back");
            int choice = readInt("Choice");
            switch (choice) {
                case 1 -> listResources();
                case 2 -> submitRequest(UserRole.BENEFICIARY);
                case 3 -> listRequests();
                case 0 -> back = true;
                default -> System.out.println("Invalid choice");
            }
        }
    }

    private void listResources() {
        List<Resource> resources = resourceService.findAll();
        if (resources.isEmpty()) {
            System.out.println("No resources found");
            return;
        }
        resources.forEach(r -> System.out.println(r.getId() + ": " + r.getName() + " (" + r.getQuantityAvailable() + " " + r.getUnit() + ")"));
    }

    private void listRequests() {
        List<ResourceRequest> requests = requestService.findAll();
        if (requests.isEmpty()) {
            System.out.println("No requests found");
            return;
        }
        requests.forEach(r -> System.out.println("Request " + r.getId() + " status=" + r.getStatus() + " resource=" + r.getResourceId() + " qty=" + r.getQuantityRequested()));
    }

    private void createResource() {
        String name = readLine("Resource name");
        String category = readLine("Category");
        String description = readLine("Description");
        int quantity = readInt("Quantity available");
        String unit = readLine("Unit");
        String location = readLine("Location");
        Resource resource = new Resource();
        resource.setName(name);
        resource.setCategory(category);
        resource.setDescription(description);
        resource.setQuantityAvailable(quantity);
        resource.setUnit(unit);
        resource.setLocation(location);
        resourceService.create(resource);
        System.out.println("Resource created with id " + resource.getId());
    }

    private void submitRequest(UserRole role) {
        long requesterId = ensureUserExists(role);
        long resourceId = readLong("Resource id");
        int quantity = readInt("Quantity requested");
        ResourceRequest request = new ResourceRequest();
        request.setRequesterId(requesterId);
        request.setResourceId(resourceId);
        request.setQuantityRequested(quantity);
        request.setStatus(RequestStatus.PENDING);
        requestService.submitRequest(request);
        System.out.println("Request submitted with id " + request.getId());
    }

    private void approveRequest() {
        long adminId = ensureUserExists(UserRole.ADMIN);
        long requestId = readLong("Request id");
        String note = readOptionalLine("Approval note (optional)");
        requestService.approveRequest(requestId, adminId, note);
        System.out.println("Request approved");
    }

    private void rejectRequest() {
        long adminId = ensureUserExists(UserRole.ADMIN);
        long requestId = readLong("Request id");
        String reason = readLine("Rejection reason");
        requestService.rejectRequest(requestId, adminId, reason);
        System.out.println("Request rejected");
    }

    private long ensureUserExists(UserRole role) {
        System.out.println("Provide your user id (or 0 to create new " + role + "):");
        long userId = readLong("User id");
        if (userId > 0) {
            Optional<User> maybe = userService.findById(userId);
            if (maybe.isPresent() && maybe.get().getRole() == role) {
                return userId;
            }
            throw new InvalidInputException("User not found for role " + role);
        }
        String name = readLine("Name");
        String email = readLine("Email");
        String phone = readLine("Phone");
        User user = switch (role) {
            case ADMIN -> new Admin(0, name, email, phone);
            case VOLUNTEER -> new Volunteer(0, name, email, phone);
            case BENEFICIARY -> new Beneficiary(0, name, email, phone);
        };
        userService.create(user);
        System.out.println("Created user with id " + user.getId());
        return user.getId();
    }

    private String readLine(String label) {
        System.out.print(label + ": ");
        String input = scanner.nextLine();
        InputValidator.requireNonEmpty(input, label);
        return input.trim();
    }

    private int readInt(String label) {
        while (true) {
            try {
                return Integer.parseInt(readLine(label));
            } catch (NumberFormatException ex) {
                System.out.println("Enter a valid number");
            }
        }
    }

    private long readLong(String label) {
        while (true) {
            try {
                return Long.parseLong(readLine(label));
            } catch (NumberFormatException ex) {
                System.out.println("Enter a valid number");
            }
        }
    }

    private String readOptionalLine(String label) {
        System.out.print(label + ": ");
        return scanner.nextLine().trim();
    }
}
