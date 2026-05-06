package project;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.BindException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import project.dao.BookingRoomDAO;
import project.dao.BookingServiceDAO;
import project.dao.CustomerDAO;
import project.dao.InvoiceDAO;
import project.dao.ReviewDAO;
import project.dao.RoomTypeDAO;
import project.dao.ServiceDAO;
import project.dao.StaffDAO;
import project.dao.UserDAO;
import project.model.BookingRoom;
import project.model.BookingService;
import project.model.Customer;
import project.model.CustomerWithUser;
import project.model.Invoice;
import project.model.Review;
import project.model.RoomType;
import project.model.Service;
import project.model.Staff;
import project.model.User;

public class WebServer {

    private static final int DEFAULT_PORT = 4567;
    private static final int MAX_PORT_TRIES = 15;
    private static final Path WEB_ROOT = resolveWebRoot();
    private static final Path FALLBACK_WEB_ROOT = Paths.get("out", "web").toAbsolutePath().normalize();

    public static void main(String[] args) throws IOException {
        int startPort = resolveStartPort(args);
        HttpServer server = null;
        int port = startPort;

        for (int i = 0; i < MAX_PORT_TRIES; i++) {
            try {
                port = startPort + i;
                server = HttpServer.create(new InetSocketAddress(port), 0);
                break;
            } catch (BindException ex) {
                if (i == MAX_PORT_TRIES - 1) {
                    throw ex;
                }
            }
        }

        if (server == null) {
            throw new IllegalStateException("Cannot start server: no available port found.");
        }

        server.createContext("/api/staff", WebServer::handleStaff);
        server.createContext("/api/staff/", WebServer::handleStaffById);

        server.createContext("/api/customers", WebServer::handleCustomers);
        server.createContext("/api/customers/", WebServer::handleCustomersById);

        server.createContext("/api/services", WebServer::handleServices);
        server.createContext("/api/services/", WebServer::handleServicesById);

        server.createContext("/api/booking-services", WebServer::handleBookingServices);
        server.createContext("/api/booking-services/", WebServer::handleBookingServicesById);

        server.createContext("/api/room-types", WebServer::handleRoomTypes);

        server.createContext("/api/bookings", WebServer::handleBookings);
        server.createContext("/api/bookings/", WebServer::handleBookingsById);

        server.createContext("/api/invoices", WebServer::handleInvoices);
        server.createContext("/api/invoices/", WebServer::handleInvoicesById);

        server.createContext("/api/reviews", WebServer::handleReviews);
        server.createContext("/api/reviews/", WebServer::handleReviewsById);

        server.createContext("/api/revenue", WebServer::handleRevenue);
        server.createContext("/api/auth/login", WebServer::handleAuthLogin);
        server.createContext("/api/auth/register", WebServer::handleAuthRegister);

        server.createContext("/css/", exchange -> serveStatic(exchange, "css"));
        server.createContext("/js/", exchange -> serveStatic(exchange, "js"));
        server.createContext("/", WebServer::serveRoot);

        System.out.println("Web server running at http://localhost:" + port);
        System.out.println("Static root: " + WEB_ROOT);
        server.start();
    }

    private static Path resolveWebRoot() {
        Path fromEnv = null;
        String env = System.getenv("WEB_ROOT");
        if (env != null && !env.trim().isEmpty()) {
            fromEnv = Paths.get(env).toAbsolutePath().normalize();
            if (Files.exists(fromEnv) && Files.isDirectory(fromEnv)) {
                return fromEnv;
            }
        }

        Path web = Paths.get("web").toAbsolutePath().normalize();
        if (Files.exists(web) && Files.isDirectory(web)) {
            return web;
        }

        Path outWeb = Paths.get("out", "web").toAbsolutePath().normalize();
        if (Files.exists(outWeb) && Files.isDirectory(outWeb)) {
            return outWeb;
        }

        return web;
    }

    private static List<Path> candidateWebRoots() {
        List<Path> roots = new ArrayList<>();
        roots.add(WEB_ROOT);
        if (!FALLBACK_WEB_ROOT.equals(WEB_ROOT)) {
            roots.add(FALLBACK_WEB_ROOT);
        }
        return roots;
    }

    private static Path findExistingWebFile(String relativePath, String fixedFolder) {
        for (Path root : candidateWebRoots()) {
            Path target = root.resolve(relativePath).normalize();
            if (fixedFolder != null) {
                Path base = root.resolve(fixedFolder).normalize();
                if (!target.startsWith(base)) {
                    continue;
                }
            } else if (!target.startsWith(root)) {
                continue;
            }

            if (Files.exists(target) && !Files.isDirectory(target)) {
                return target;
            }
        }
        return null;
    }

    private static int resolveStartPort(String[] args) {
        if (args != null && args.length > 0) {
            int fromArgs = parseIntSafe(args[0], -1);
            if (fromArgs > 0) {
                return fromArgs;
            }
        }

        String fromEnv = System.getenv("PORT");
        int fromEnvPort = parseIntSafe(fromEnv, -1);
        if (fromEnvPort > 0) {
            return fromEnvPort;
        }

        return DEFAULT_PORT;
    }

    private static boolean isOptions(HttpExchange exchange) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendOptions(exchange);
            return true;
        }
        return false;
    }

    private static void handleStaff(HttpExchange exchange) throws IOException {
        if (isOptions(exchange)) {
            return;
        }

        StaffDAO dao = new StaffDAO();
        String method = exchange.getRequestMethod();

        try {
            if ("GET".equalsIgnoreCase(method)) {
                sendJson(exchange, 200, staffListToJson(dao.getAll()));
                return;
            }

            if ("POST".equalsIgnoreCase(method)) {
                Staff staff = staffFromJson(readBody(exchange));
                dao.addStaff(staff);
                sendJson(exchange, 201, "{\"ok\":true}");
                return;
            }

            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
        } catch (RuntimeException ex) {
            sendJson(exchange, 400, "{\"error\":\"Invalid request\"}");
        } catch (Exception ex) {
            ex.printStackTrace();
            sendJson(exchange, 500, "{\"error\":\"Internal server error\"}");
        }
    }

    private static void handleStaffById(HttpExchange exchange) throws IOException {
        if (isOptions(exchange)) {
            return;
        }

        String idRaw = exchange.getRequestURI().getPath().replaceFirst("^/api/staff/", "").trim();
        if (idRaw.isEmpty()) {
            handleStaff(exchange);
            return;
        }

        int id = parseIntSafe(idRaw, -1);
        if (id <= 0) {
            sendJson(exchange, 400, "{\"error\":\"Invalid id\"}");
            return;
        }

        StaffDAO dao = new StaffDAO();
        String method = exchange.getRequestMethod();

        try {
            if ("PUT".equalsIgnoreCase(method)) {
                Staff staff = staffFromJson(readBody(exchange));
                staff.id = id;
                dao.updateStaff(staff);
                sendJson(exchange, 200, "{\"ok\":true}");
                return;
            }

            if ("DELETE".equalsIgnoreCase(method)) {
                dao.deleteStaff(id);
                sendJson(exchange, 200, "{\"ok\":true}");
                return;
            }

            if ("GET".equalsIgnoreCase(method)) {
                List<Staff> all = dao.getAll();
                Staff found = null;
                for (Staff s : all) {
                    if (s.id == id) {
                        found = s;
                        break;
                    }
                }
                if (found == null) {
                    sendJson(exchange, 404, "{\"error\":\"Not found\"}");
                } else {
                    sendJson(exchange, 200, staffToJson(found));
                }
                return;
            }

            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
        } catch (Exception ex) {
            ex.printStackTrace();
            sendJson(exchange, 500, "{\"error\":\"Internal server error\"}");
        }
    }

    private static void handleCustomers(HttpExchange exchange) throws IOException {
        if (isOptions(exchange)) {
            return;
        }

        CustomerDAO dao = new CustomerDAO();
        String method = exchange.getRequestMethod();

        try {
            if ("GET".equalsIgnoreCase(method)) {
                sendJson(exchange, 200, customerWithUserListToJson(dao.getAllCustomersWithUser()));
                return;
            }

            if ("POST".equalsIgnoreCase(method)) {
                Customer customer = customerFromJson(readBody(exchange));
                boolean ok = dao.addCustomer(customer);
                sendJson(exchange, ok ? 201 : 400, ok ? "{\"ok\":true}" : "{\"error\":\"Failed to add customer\"}");
                return;
            }

            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
        } catch (RuntimeException ex) {
            sendJson(exchange, 400, "{\"error\":\"Invalid request\"}");
        } catch (Exception ex) {
            ex.printStackTrace();
            sendJson(exchange, 500, "{\"error\":\"Internal server error\"}");
        }
    }

    private static void handleCustomersById(HttpExchange exchange) throws IOException {
        if (isOptions(exchange)) {
            return;
        }

        String idRaw = exchange.getRequestURI().getPath().replaceFirst("^/api/customers/", "").trim();
        if (idRaw.isEmpty()) {
            handleCustomers(exchange);
            return;
        }

        int id = parseIntSafe(idRaw, -1);
        if (id <= 0) {
            sendJson(exchange, 400, "{\"error\":\"Invalid id\"}");
            return;
        }

        CustomerDAO dao = new CustomerDAO();
        String method = exchange.getRequestMethod();

        try {
            if ("GET".equalsIgnoreCase(method)) {
                Customer customer = dao.getCustomerByUserId(id);
                if (customer == null) {
                    sendJson(exchange, 404, "{\"error\":\"Not found\"}");
                } else {
                    sendJson(exchange, 200, customerToJson(customer));
                }
                return;
            }

            if ("PUT".equalsIgnoreCase(method)) {
                Customer customer = customerFromJson(readBody(exchange));
                boolean ok = dao.updateCustomer(id, customer.getAddress(), customer.getMembershipLevel());
                sendJson(exchange, ok ? 200 : 404, ok ? "{\"ok\":true}" : "{\"error\":\"Failed to update\"}");
                return;
            }

            if ("DELETE".equalsIgnoreCase(method)) {
                boolean ok = dao.deleteCustomerByUserId(id);
                sendJson(exchange, ok ? 200 : 404, ok ? "{\"ok\":true}" : "{\"error\":\"Failed to delete\"}");
                return;
            }

            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
        } catch (Exception ex) {
            ex.printStackTrace();
            sendJson(exchange, 500, "{\"error\":\"Internal server error\"}");
        }
    }

    private static void handleServices(HttpExchange exchange) throws IOException {
        if (isOptions(exchange)) {
            return;
        }

        ServiceDAO dao = new ServiceDAO();
        String method = exchange.getRequestMethod();

        try {
            if ("GET".equalsIgnoreCase(method)) {
                sendJson(exchange, 200, serviceListToJson(dao.getAllServices()));
                return;
            }

            if ("POST".equalsIgnoreCase(method)) {
                Service service = serviceFromJson(readBody(exchange));
                boolean ok = dao.addService(service);
                sendJson(exchange, ok ? 201 : 400, ok ? "{\"ok\":true}" : "{\"error\":\"Failed to add service\"}");
                return;
            }

            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
        } catch (RuntimeException ex) {
            sendJson(exchange, 400, "{\"error\":\"Invalid request\"}");
        } catch (Exception ex) {
            ex.printStackTrace();
            sendJson(exchange, 500, "{\"error\":\"Internal server error\"}");
        }
    }

    private static void handleServicesById(HttpExchange exchange) throws IOException {
        if (isOptions(exchange)) {
            return;
        }

        String idRaw = exchange.getRequestURI().getPath().replaceFirst("^/api/services/", "").trim();
        if (idRaw.isEmpty()) {
            handleServices(exchange);
            return;
        }

        int id = parseIntSafe(idRaw, -1);
        if (id <= 0) {
            sendJson(exchange, 400, "{\"error\":\"Invalid id\"}");
            return;
        }

        ServiceDAO dao = new ServiceDAO();
        String method = exchange.getRequestMethod();

        try {
            if ("GET".equalsIgnoreCase(method)) {
                Service service = dao.getServiceById(id);
                if (service == null) {
                    sendJson(exchange, 404, "{\"error\":\"Not found\"}");
                } else {
                    sendJson(exchange, 200, serviceToJson(service));
                }
                return;
            }

            if ("PUT".equalsIgnoreCase(method)) {
                Service service = serviceFromJson(readBody(exchange));
                service.setId(id);
                boolean ok = dao.updateService(service);
                sendJson(exchange, ok ? 200 : 404, ok ? "{\"ok\":true}" : "{\"error\":\"Failed to update\"}");
                return;
            }

            if ("DELETE".equalsIgnoreCase(method)) {
                boolean ok = dao.deleteService(id);
                sendJson(exchange, ok ? 200 : 404, ok ? "{\"ok\":true}" : "{\"error\":\"Failed to delete\"}");
                return;
            }

            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
        } catch (Exception ex) {
            ex.printStackTrace();
            sendJson(exchange, 500, "{\"error\":\"Internal server error\"}");
        }
    }

    private static void handleRoomTypes(HttpExchange exchange) throws IOException {
        if (isOptions(exchange)) {
            return;
        }

        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }

        try {
            RoomTypeDAO dao = new RoomTypeDAO();
            sendJson(exchange, 200, roomTypeListToJson(dao.getAllRoomTypes()));
        } catch (Exception ex) {
            ex.printStackTrace();
            sendJson(exchange, 500, "{\"error\":\"Internal server error\"}");
        }
    }

    private static void handleBookingServices(HttpExchange exchange) throws IOException {
        if (isOptions(exchange)) {
            return;
        }

        BookingServiceDAO dao = new BookingServiceDAO();
        String method = exchange.getRequestMethod();

        try {
            if ("GET".equalsIgnoreCase(method)) {
                Map<String, String> q = parseQuery(exchange.getRequestURI().getRawQuery());
                int userId = parseIntSafe(q.get("userId"), -1);
                if (userId > 0) {
                    sendJson(exchange, 200, bookingServiceListToJson(dao.getBookedServicesByUserId(userId)));
                } else {
                    // admin: return all booked services
                    sendJson(exchange, 200, bookingServiceListToJson(dao.getAllBookedServices()));
                }
                return;
            }

            if ("POST".equalsIgnoreCase(method)) {
                String body = readBody(exchange);
                int userId = extractJsonInt(body, "userId");
                int serviceId = extractJsonInt(body, "serviceId");
                int quantity = extractJsonInt(body, "quantity");
                if (userId <= 0 || serviceId <= 0 || quantity <= 0) {
                    sendJson(exchange, 400, "{\"error\":\"Missing required fields\"}");
                    return;
                }

                boolean ok = dao.addBookingService(userId, serviceId, quantity);
                sendJson(exchange, ok ? 201 : 400, ok ? "{\"ok\":true}" : "{\"error\":\"Failed to add booking service\"}");
                return;
            }

            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
        } catch (RuntimeException ex) {
            sendJson(exchange, 400, "{\"error\":\"Invalid request\"}");
        } catch (Exception ex) {
            ex.printStackTrace();
            sendJson(exchange, 500, "{\"error\":\"Internal server error\"}");
        }
    }

    private static void handleBookingServicesById(HttpExchange exchange) throws IOException {
        if (isOptions(exchange)) {
            return;
        }

        String idRaw = exchange.getRequestURI().getPath().replaceFirst("^/api/booking-services/", "").trim();
        if (idRaw.isEmpty()) {
            handleBookingServices(exchange);
            return;
        }

        int id = parseIntSafe(idRaw, -1);
        if (id <= 0) {
            sendJson(exchange, 400, "{\"error\":\"Invalid id\"}");
            return;
        }

        String method = exchange.getRequestMethod();
        if (!"DELETE".equalsIgnoreCase(method)) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }

        try {
            Map<String, String> q = parseQuery(exchange.getRequestURI().getRawQuery());
            int userId = parseIntSafe(q.get("userId"), -1);
            if (userId <= 0) {
                sendJson(exchange, 400, "{\"error\":\"Query param userId is required\"}");
                return;
            }

            BookingServiceDAO dao = new BookingServiceDAO();
            boolean ok = dao.removeBookingServiceById(userId, id);
            sendJson(exchange, ok ? 200 : 404, ok ? "{\"ok\":true}" : "{\"error\":\"Failed to delete\"}");
        } catch (Exception ex) {
            ex.printStackTrace();
            sendJson(exchange, 500, "{\"error\":\"Internal server error\"}");
        }
    }

    private static void handleBookings(HttpExchange exchange) throws IOException {
        if (isOptions(exchange)) {
            return;
        }

        BookingRoomDAO dao = new BookingRoomDAO();
        String method = exchange.getRequestMethod();

        try {
            if ("GET".equalsIgnoreCase(method)) {
                Map<String, String> q = parseQuery(exchange.getRequestURI().getRawQuery());
                int userId = parseIntSafe(q.get("userId"), -1);
                if (userId > 0) {
                    sendJson(exchange, 200, bookingListToJson(dao.getBookingsByUserId(userId)));
                } else {
                    // admin: return all bookings
                    sendJson(exchange, 200, bookingListToJson(dao.getAllBookings()));
                }
                return;
            }

            if ("POST".equalsIgnoreCase(method)) {
                BookingRoom booking = bookingFromJson(readBody(exchange));
                boolean ok = dao.createBookingRoom(
                    booking.getUserId(),
                    booking.getRoomtypeId(),
                    booking.getCheckInDate(),
                    booking.getCheckOutDate()
                );
                sendJson(exchange, ok ? 201 : 400, ok ? "{\"ok\":true}" : "{\"error\":\"Failed to create booking\"}");
                return;
            }

            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
        } catch (RuntimeException ex) {
            sendJson(exchange, 400, "{\"error\":\"Invalid request\"}");
        } catch (Exception ex) {
            ex.printStackTrace();
            sendJson(exchange, 500, "{\"error\":\"Internal server error\"}");
        }
    }

    private static void handleBookingsById(HttpExchange exchange) throws IOException {
        if (isOptions(exchange)) {
            return;
        }

        String idRaw = exchange.getRequestURI().getPath().replaceFirst("^/api/bookings/", "").trim();
        if (idRaw.isEmpty()) {
            handleBookings(exchange);
            return;
        }

        int id = parseIntSafe(idRaw, -1);
        if (id <= 0) {
            sendJson(exchange, 400, "{\"error\":\"Invalid id\"}");
            return;
        }

        BookingRoomDAO dao = new BookingRoomDAO();
        String method = exchange.getRequestMethod();

        try {
            if ("PUT".equalsIgnoreCase(method)) {
                BookingRoom booking = bookingFromJson(readBody(exchange));
                boolean ok = dao.updateBookingRoom(id, booking.getCheckInDate(), booking.getCheckOutDate());
                sendJson(exchange, ok ? 200 : 404, ok ? "{\"ok\":true}" : "{\"error\":\"Failed to update\"}");
                return;
            }

            if ("DELETE".equalsIgnoreCase(method)) {
                boolean ok = dao.deleteBookingRoom(id);
                sendJson(exchange, ok ? 200 : 404, ok ? "{\"ok\":true}" : "{\"error\":\"Failed to delete\"}");
                return;
            }

            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
        } catch (Exception ex) {
            ex.printStackTrace();
            sendJson(exchange, 500, "{\"error\":\"Internal server error\"}");
        }
    }

    private static void handleInvoices(HttpExchange exchange) throws IOException {
        if (isOptions(exchange)) {
            return;
        }

        InvoiceDAO dao = new InvoiceDAO();
        String method = exchange.getRequestMethod();

        try {
            if ("GET".equalsIgnoreCase(method)) {
                Map<String, String> q = parseQuery(exchange.getRequestURI().getRawQuery());
                int userId = parseIntSafe(q.get("userId"), -1);
                List<Invoice> rows = userId > 0 ? dao.getInvoicesByUserId(userId) : dao.getAllInvoices();
                sendJson(exchange, 200, invoiceListToJson(rows));
                return;
            }

            if ("POST".equalsIgnoreCase(method)) {
                Invoice invoice = invoiceFromJson(readBody(exchange));
                String status = invoice.getStatus().isEmpty() ? "unpaid" : invoice.getStatus();
                boolean ok = dao.createInvoice(
                    invoice.getUserId(),
                    invoice.getBookingRoomId(),
                    invoice.getTotalRoomPrice(),
                    invoice.getTotalServicePrice(),
                    invoice.getTotalPrice(),
                    status
                );
                sendJson(exchange, ok ? 201 : 400, ok ? "{\"ok\":true}" : "{\"error\":\"Failed to create invoice\"}");
                return;
            }

            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
        } catch (RuntimeException ex) {
            sendJson(exchange, 400, "{\"error\":\"Invalid request\"}");
        } catch (Exception ex) {
            ex.printStackTrace();
            sendJson(exchange, 500, "{\"error\":\"Internal server error\"}");
        }
    }

    private static void handleInvoicesById(HttpExchange exchange) throws IOException {
        if (isOptions(exchange)) {
            return;
        }

        String idRaw = exchange.getRequestURI().getPath().replaceFirst("^/api/invoices/", "").trim();
        if (idRaw.isEmpty()) {
            handleInvoices(exchange);
            return;
        }

        int id = parseIntSafe(idRaw, -1);
        if (id <= 0) {
            sendJson(exchange, 400, "{\"error\":\"Invalid id\"}");
            return;
        }

        InvoiceDAO dao = new InvoiceDAO();
        String method = exchange.getRequestMethod();

        try {
            if ("GET".equalsIgnoreCase(method)) {
                Invoice invoice = dao.getInvoiceById(id);
                if (invoice == null) {
                    sendJson(exchange, 404, "{\"error\":\"Not found\"}");
                } else {
                    sendJson(exchange, 200, invoiceToJson(invoice));
                }
                return;
            }

            if ("PUT".equalsIgnoreCase(method)) {
                Invoice invoice = invoiceFromJson(readBody(exchange));
                boolean ok = dao.updateInvoice(
                    id,
                    invoice.getTotalRoomPrice(),
                    invoice.getTotalServicePrice(),
                    invoice.getTotalPrice()
                );
                sendJson(exchange, ok ? 200 : 404, ok ? "{\"ok\":true}" : "{\"error\":\"Failed to update\"}");
                return;
            }

            if ("PATCH".equalsIgnoreCase(method)) {
                String body = readBody(exchange);
                String status = extractJsonString(body, "status");
                if (status.isEmpty()) {
                    sendJson(exchange, 400, "{\"error\":\"status is required\"}");
                    return;
                }
                boolean ok = dao.updateInvoiceStatus(id, status);
                sendJson(exchange, ok ? 200 : 404, ok ? "{\"ok\":true}" : "{\"error\":\"Failed to update status\"}");
                return;
            }

            if ("DELETE".equalsIgnoreCase(method)) {
                boolean ok = dao.deleteInvoice(id);
                sendJson(exchange, ok ? 200 : 404, ok ? "{\"ok\":true}" : "{\"error\":\"Failed to delete\"}");
                return;
            }

            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
        } catch (Exception ex) {
            ex.printStackTrace();
            sendJson(exchange, 500, "{\"error\":\"Internal server error\"}");
        }
    }

    private static void handleReviews(HttpExchange exchange) throws IOException {
        if (isOptions(exchange)) {
            return;
        }

        ReviewDAO dao = new ReviewDAO();
        String method = exchange.getRequestMethod();

        try {
            if ("GET".equalsIgnoreCase(method)) {
                Map<String, String> q = parseQuery(exchange.getRequestURI().getRawQuery());
                int userId = parseIntSafe(q.get("userId"), -1);
                int bookingRoomId = parseIntSafe(q.get("bookingRoomId"), -1);
                List<Review> rows;
                if (userId > 0) {
                    rows = dao.getReviewsByUserId(userId);
                } else if (bookingRoomId > 0) {
                    rows = dao.getReviewsByBookingRoomId(bookingRoomId);
                } else {
                    rows = dao.getAllReviews();
                }
                sendJson(exchange, 200, reviewListToJson(rows));
                return;
            }

            if ("POST".equalsIgnoreCase(method)) {
                Review review = reviewFromJson(readBody(exchange));
                boolean ok = dao.addReview(
                    review.getUserId(),
                    review.getBookingRoomId(),
                    review.getRating(),
                    review.getComment()
                );
                sendJson(exchange, ok ? 201 : 400, ok ? "{\"ok\":true}" : "{\"error\":\"Failed to add review\"}");
                return;
            }

            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
        } catch (RuntimeException ex) {
            sendJson(exchange, 400, "{\"error\":\"Invalid request\"}");
        } catch (Exception ex) {
            ex.printStackTrace();
            sendJson(exchange, 500, "{\"error\":\"Internal server error\"}");
        }
    }

    private static void handleReviewsById(HttpExchange exchange) throws IOException {
        if (isOptions(exchange)) {
            return;
        }

        String idRaw = exchange.getRequestURI().getPath().replaceFirst("^/api/reviews/", "").trim();
        if (idRaw.isEmpty()) {
            handleReviews(exchange);
            return;
        }

        int id = parseIntSafe(idRaw, -1);
        if (id <= 0) {
            sendJson(exchange, 400, "{\"error\":\"Invalid id\"}");
            return;
        }

        ReviewDAO dao = new ReviewDAO();
        String method = exchange.getRequestMethod();

        try {
            if ("GET".equalsIgnoreCase(method)) {
                Review review = dao.getReviewById(id);
                if (review == null) {
                    sendJson(exchange, 404, "{\"error\":\"Not found\"}");
                } else {
                    sendJson(exchange, 200, reviewToJson(review));
                }
                return;
            }

            if ("PUT".equalsIgnoreCase(method)) {
                Review review = reviewFromJson(readBody(exchange));
                boolean ok = dao.updateReview(id, review.getRating(), review.getComment());
                sendJson(exchange, ok ? 200 : 404, ok ? "{\"ok\":true}" : "{\"error\":\"Failed to update\"}");
                return;
            }

            if ("DELETE".equalsIgnoreCase(method)) {
                boolean ok = dao.deleteReview(id);
                sendJson(exchange, ok ? 200 : 404, ok ? "{\"ok\":true}" : "{\"error\":\"Failed to delete\"}");
                return;
            }

            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
        } catch (Exception ex) {
            ex.printStackTrace();
            sendJson(exchange, 500, "{\"error\":\"Internal server error\"}");
        }
    }

    private static void handleRevenue(HttpExchange exchange) throws IOException {
        if (isOptions(exchange)) {
            return;
        }

        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }

        try {
            Map<String, String> q = parseQuery(exchange.getRequestURI().getRawQuery());
            int userId = parseIntSafe(q.get("userId"), -1);
            InvoiceDAO dao = new InvoiceDAO();
            List<Invoice> rows = userId > 0 ? dao.getInvoicesByUserId(userId) : dao.getAllInvoices();

            double room = 0.0;
            double service = 0.0;
            double total = 0.0;
            double paid = 0.0;
            int paidCount = 0;

            for (Invoice i : rows) {
                room += i.getTotalRoomPrice();
                service += i.getTotalServicePrice();
                total += i.getTotalPrice();
                if ("paid".equalsIgnoreCase(i.getStatus())) {
                    paid += i.getTotalPrice();
                    paidCount++;
                }
            }

            String json = "{"
                + "\"invoiceCount\":" + rows.size() + ","
                + "\"paidInvoiceCount\":" + paidCount + ","
                + "\"roomRevenue\":" + room + ","
                + "\"serviceRevenue\":" + service + ","
                + "\"totalRevenue\":" + total + ","
                + "\"paidRevenue\":" + paid
                + "}";

            sendJson(exchange, 200, json);
        } catch (Exception ex) {
            ex.printStackTrace();
            sendJson(exchange, 500, "{\"error\":\"Internal server error\"}");
        }
    }

    private static void handleAuthLogin(HttpExchange exchange) throws IOException {
        if (isOptions(exchange)) {
            return;
        }

        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }

        try {
            String body = readBody(exchange);
            String username = extractJsonString(body, "username");
            String password = extractJsonString(body, "password");

            if (username.isEmpty() || password.isEmpty()) {
                sendJson(exchange, 400, "{\"error\":\"username and password are required\"}");
                return;
            }

            UserDAO dao = new UserDAO();
            User user = dao.login(username, password);
            if (user == null) {
                sendJson(exchange, 401, "{\"error\":\"Invalid username or password\"}");
                return;
            }

            String json = "{" +
                "\"ok\":true," +
                "\"user\":{" +
                "\"id\":" + user.getId() + "," +
                "\"username\":\"" + escape(user.getUsername()) + "\"," +
                "\"type\":\"" + escape(user.getType()) + "\"," +
                "\"fullName\":\"" + escape(user.getFullName()) + "\"," +
                "\"email\":\"" + escape(user.getEmail()) + "\"," +
                "\"phone\":\"" + escape(user.getPhone()) + "\"" +
                "}" +
                "}";

            sendJson(exchange, 200, json);
        } catch (Exception ex) {
            ex.printStackTrace();
            sendJson(exchange, 500, "{\"error\":\"Internal server error\"}");
        }
    }

    private static void handleAuthRegister(HttpExchange exchange) throws IOException {
        if (isOptions(exchange)) {
            return;
        }

        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }

        try {
            String body = readBody(exchange);
            String username = extractJsonString(body, "username");
            String password = extractJsonString(body, "password");
            String fullName = extractJsonString(body, "fullName");
            String email = extractJsonString(body, "email");
            String phone = extractJsonString(body, "phone");
            String address = extractJsonString(body, "address");

            if (username.isEmpty() || password.isEmpty() || fullName.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                sendJson(exchange, 400, "{\"error\":\"Missing required fields\"}");
                return;
            }

            UserDAO dao = new UserDAO();
            boolean ok = dao.registerCustomer(username, password, fullName, email, phone, address);
            if (!ok) {
                sendJson(exchange, 409, "{\"error\":\"Register failed (username may exist)\"}");
                return;
            }

            sendJson(exchange, 201, "{\"ok\":true}");
        } catch (Exception ex) {
            ex.printStackTrace();
            sendJson(exchange, 500, "{\"error\":\"Internal server error\"}");
        }
    }

    private static void serveRoot(HttpExchange exchange) throws IOException {
        if (isOptions(exchange)) {
            return;
        }

        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendText(exchange, 405, "Method not allowed");
            return;
        }

        String requestPath = exchange.getRequestURI().getPath();
        if ("/".equals(requestPath) || requestPath.trim().isEmpty()) {
            requestPath = "/html/index.html";
        }

        Path target = findExistingWebFile(requestPath.substring(1), null);
        if (target == null) {
            sendText(exchange, 404, "Not found");
            return;
        }

        sendBytes(exchange, 200, contentType(target.getFileName().toString()), Files.readAllBytes(target));
    }

    private static void serveStatic(HttpExchange exchange, String folder) throws IOException {
        if (isOptions(exchange)) {
            return;
        }

        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendText(exchange, 405, "Method not allowed");
            return;
        }

        String requestPath = exchange.getRequestURI().getPath();
        Path target = findExistingWebFile(requestPath.substring(1), folder);
        if (target == null) {
            sendText(exchange, 404, "Not found");
            return;
        }

        sendBytes(exchange, 200, contentType(target.getFileName().toString()), Files.readAllBytes(target));
    }

    private static Map<String, String> parseQuery(String rawQuery) {
        Map<String, String> result = new HashMap<>();
        if (rawQuery == null || rawQuery.trim().isEmpty()) {
            return result;
        }

        String[] pairs = rawQuery.split("&");
        for (String pair : pairs) {
            if (pair == null || pair.trim().isEmpty()) {
                continue;
            }
            int idx = pair.indexOf('=');
            if (idx < 0) {
                result.put(urlDecode(pair), "");
            } else {
                String key = urlDecode(pair.substring(0, idx));
                String value = urlDecode(pair.substring(idx + 1));
                result.put(key, value);
            }
        }
        return result;
    }

    private static String urlDecode(String value) {
        try {
            return URLDecoder.decode(value, StandardCharsets.UTF_8.name());
        } catch (Exception ex) {
            return value;
        }
    }

    private static Staff staffFromJson(String json) {
        String name = extractJsonString(json, "name");
        int year = extractJsonInt(json, "year");
        String phone = extractJsonString(json, "phone");
        if (phone.isEmpty()) {
            phone = extractJsonString(json, "sdt");
        }
        String email = extractJsonString(json, "email");
        String position = extractJsonString(json, "position");
        if (position.isEmpty()) {
            position = extractJsonString(json, "chucvu");
        }
        return new Staff(0, name, year, phone, email, position);
    }

    private static Customer customerFromJson(String json) {
        int userId = extractJsonInt(json, "userId");
        String address = extractJsonString(json, "address");
        String membership = extractJsonString(json, "membershipLevel");
        return new Customer(0, userId, address, membership, "");
    }

    private static Service serviceFromJson(String json) {
        String serviceName = extractJsonString(json, "serviceName");
        if (serviceName.isEmpty()) {
            serviceName = extractJsonString(json, "service_name");
        }
        String type = extractJsonString(json, "type");
        double price = extractJsonDouble(json, "price");
        String unit = extractJsonString(json, "unit");
        int capacity = extractJsonInt(json, "capacity");
        String level = extractJsonString(json, "level");
        return new Service(0, serviceName, type, price, unit, capacity, level);
    }

    private static BookingRoom bookingFromJson(String json) {
        int userId = extractJsonInt(json, "userId");
        int roomTypeId = extractJsonInt(json, "roomtypeId");
        String checkInDate = extractJsonString(json, "checkInDate");
        String checkOutDate = extractJsonString(json, "checkOutDate");
        return new BookingRoom(0, userId, roomTypeId, checkInDate, checkOutDate, null);
    }

    private static Invoice invoiceFromJson(String json) {
        int userId = extractJsonInt(json, "userId");
        int bookingRoomId = extractJsonInt(json, "bookingRoomId");
        double totalRoomPrice = extractJsonDouble(json, "totalRoomPrice");
        double totalServicePrice = extractJsonDouble(json, "totalServicePrice");
        double totalPrice = extractJsonDouble(json, "totalPrice");
        String status = extractJsonString(json, "status");
        return new Invoice(0, userId, bookingRoomId, totalRoomPrice, totalServicePrice, totalPrice, status, "");
    }

    private static Review reviewFromJson(String json) {
        int userId = extractJsonInt(json, "userId");
        int bookingRoomId = extractJsonInt(json, "bookingRoomId");
        int rating = extractJsonInt(json, "rating");
        String comment = extractJsonString(json, "comment");
        return new Review(0, userId, bookingRoomId, rating, comment, "");
    }

    private static String staffToJson(Staff s) {
        return "{" +
            "\"id\":" + s.id + "," +
            "\"name\":\"" + escape(s.name) + "\"," +
            "\"year\":" + s.year + "," +
            "\"phone\":\"" + escape(s.phone) + "\"," +
            "\"email\":\"" + escape(s.email) + "\"," +
            "\"position\":\"" + escape(s.position) + "\"" +
            "}";
    }

    private static String staffListToJson(List<Staff> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(staffToJson(list.get(i)));
        }
        sb.append(']');
        return sb.toString();
    }

    private static String customerToJson(Customer c) {
        return "{" +
            "\"id\":" + c.getId() + "," +
            "\"userId\":" + c.getUserId() + "," +
            "\"address\":\"" + escape(c.getAddress()) + "\"," +
            "\"membershipLevel\":\"" + escape(c.getMembershipLevel()) + "\"" +
            "}";
    }

    private static String customerWithUserListToJson(List<CustomerWithUser> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            CustomerWithUser c = list.get(i);
            if (i > 0) {
                sb.append(',');
            }
            sb.append("{")
                .append("\"userId\":").append(c.getUserId()).append(',')
                .append("\"username\":\"").append(escape(c.getUsername())).append("\",")
                .append("\"fullName\":\"").append(escape(c.getFullName())).append("\",")
                .append("\"email\":\"").append(escape(c.getEmail())).append("\",")
                .append("\"phone\":\"").append(escape(c.getPhone())).append("\",")
                .append("\"customerId\":").append(c.getCustomerId()).append(',')
                .append("\"address\":\"").append(escape(c.getAddress())).append("\",")
                .append("\"membershipLevel\":\"").append(escape(c.getMembershipLevel())).append("\"")
                .append("}");
        }
        sb.append(']');
        return sb.toString();
    }

    private static String serviceToJson(Service s) {
        return "{" +
            "\"id\":" + s.getId() + "," +
            "\"serviceName\":\"" + escape(s.getService_name()) + "\"," +
            "\"type\":\"" + escape(s.getType()) + "\"," +
            "\"price\":" + s.getPrice() + "," +
            "\"unit\":\"" + escape(s.getUnit()) + "\"," +
            "\"capacity\":" + s.getCapacity() + "," +
            "\"level\":\"" + escape(s.getLevel()) + "\"" +
            "}";
    }

    private static String serviceListToJson(List<Service> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(serviceToJson(list.get(i)));
        }
        sb.append(']');
        return sb.toString();
    }

    private static String bookingServiceToJson(BookingService bookingService) {
        return "{" +
            "\"bookingServiceId\":" + bookingService.getBookingServiceId() + "," +
            "\"serviceId\":" + bookingService.getServiceId() + "," +
            "\"serviceName\":\"" + escape(bookingService.getServiceName()) + "\"," +
            "\"quantity\":" + bookingService.getQuantity() + "," +
            "\"price\":" + bookingService.getGia() + "," +
            "\"createAt\":\"" + escape(bookingService.getCreateAt()) + "\"" +
            "}";
    }

    private static String bookingServiceListToJson(List<BookingService> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(bookingServiceToJson(list.get(i)));
        }
        sb.append(']');
        return sb.toString();
    }

    private static String roomTypeToJson(RoomType roomType) {
        return "{" +
            "\"id\":" + roomType.getId() + "," +
            "\"name\":\"" + escape(roomType.getName()) + "\"," +
            "\"capacity\":" + roomType.getCapacity() + "," +
            "\"pricePerDay\":" + roomType.getPricePerDay() + "," +
            "\"description\":\"" + escape(roomType.getDescription()) + "\"" +
            "}";
    }

    private static String roomTypeListToJson(List<RoomType> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(roomTypeToJson(list.get(i)));
        }
        sb.append(']');
        return sb.toString();
    }

    private static String bookingListToJson(List<BookingRoom> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            BookingRoom b = list.get(i);
            if (i > 0) {
                sb.append(',');
            }
            sb.append("{")
                .append("\"id\":").append(b.getId()).append(',')
                .append("\"userId\":").append(b.getUserId()).append(',')
                .append("\"roomtypeId\":").append(b.getRoomtypeId()).append(',')
                .append("\"checkInDate\":\"").append(escape(b.getCheckInDate())).append("\",")
                .append("\"checkOutDate\":\"").append(escape(b.getCheckOutDate())).append("\"")
                .append("}");
        }
        sb.append(']');
        return sb.toString();
    }

    private static String invoiceToJson(Invoice i) {
        return "{" +
            "\"id\":" + i.getId() + "," +
            "\"userId\":" + i.getUserId() + "," +
            "\"bookingRoomId\":" + i.getBookingRoomId() + "," +
            "\"totalRoomPrice\":" + i.getTotalRoomPrice() + "," +
            "\"totalServicePrice\":" + i.getTotalServicePrice() + "," +
            "\"totalPrice\":" + i.getTotalPrice() + "," +
            "\"status\":\"" + escape(i.getStatus()) + "\"," +
            "\"createdAt\":\"" + escape(i.getCreatedAt()) + "\"" +
            "}";
    }

    private static String invoiceListToJson(List<Invoice> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(invoiceToJson(list.get(i)));
        }
        sb.append(']');
        return sb.toString();
    }

    private static String reviewToJson(Review r) {
        return "{" +
            "\"id\":" + r.getId() + "," +
            "\"userId\":" + r.getUserId() + "," +
            "\"bookingRoomId\":" + r.getBookingRoomId() + "," +
            "\"rating\":" + r.getRating() + "," +
            "\"comment\":\"" + escape(r.getComment()) + "\"" +
            "}";
    }

    private static String reviewListToJson(List<Review> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(reviewToJson(list.get(i)));
        }
        sb.append(']');
        return sb.toString();
    }

    private static String extractJsonString(String json, String key) {
        if (json == null) {
            return "";
        }
        int keyPos = json.indexOf('"' + key + '"');
        if (keyPos < 0) {
            return "";
        }
        int colonPos = json.indexOf(':', keyPos);
        if (colonPos < 0) {
            return "";
        }
        int valueStart = colonPos + 1;
        while (valueStart < json.length() && Character.isWhitespace(json.charAt(valueStart))) {
            valueStart++;
        }
        if (valueStart >= json.length() || json.charAt(valueStart) != '"') {
            return "";
        }

        valueStart++;
        int valueEnd = valueStart;
        StringBuilder sb = new StringBuilder();
        while (valueEnd < json.length()) {
            char c = json.charAt(valueEnd);
            if (c == '\\' && valueEnd + 1 < json.length()) {
                valueEnd++;
                char next = json.charAt(valueEnd);
                if (next == '"' || next == '\\') {
                    sb.append(next);
                } else if (next == 'n') {
                    sb.append('\n');
                } else if (next == 'r') {
                    sb.append('\r');
                } else {
                    sb.append(next);
                }
            } else if (c == '"') {
                break;
            } else {
                sb.append(c);
            }
            valueEnd++;
        }
        return sb.toString();
    }

    private static int extractJsonInt(String json, String key) {
        if (json == null) {
            return 0;
        }
        int keyPos = json.indexOf('"' + key + '"');
        if (keyPos < 0) {
            return 0;
        }
        int colonPos = json.indexOf(':', keyPos);
        if (colonPos < 0) {
            return 0;
        }
        int valueStart = colonPos + 1;
        while (valueStart < json.length() && Character.isWhitespace(json.charAt(valueStart))) {
            valueStart++;
        }
        int valueEnd = valueStart;
        while (valueEnd < json.length() && (Character.isDigit(json.charAt(valueEnd)) || json.charAt(valueEnd) == '-')) {
            valueEnd++;
        }
        if (valueStart >= json.length() || valueStart == valueEnd) {
            return 0;
        }
        try {
            return Integer.parseInt(json.substring(valueStart, valueEnd));
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private static double extractJsonDouble(String json, String key) {
        if (json == null) {
            return 0.0;
        }
        int keyPos = json.indexOf('"' + key + '"');
        if (keyPos < 0) {
            return 0.0;
        }
        int colonPos = json.indexOf(':', keyPos);
        if (colonPos < 0) {
            return 0.0;
        }
        int valueStart = colonPos + 1;
        while (valueStart < json.length() && Character.isWhitespace(json.charAt(valueStart))) {
            valueStart++;
        }
        int valueEnd = valueStart;
        while (valueEnd < json.length() && (Character.isDigit(json.charAt(valueEnd)) || json.charAt(valueEnd) == '.' || json.charAt(valueEnd) == '-')) {
            valueEnd++;
        }
        if (valueStart >= json.length() || valueStart == valueEnd) {
            return 0.0;
        }
        try {
            return Double.parseDouble(json.substring(valueStart, valueEnd));
        } catch (NumberFormatException ex) {
            return 0.0;
        }
    }

    private static int parseIntSafe(String value, int fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r");
    }

    private static String contentType(String fileName) {
        String lower = fileName.toLowerCase();
        if (lower.endsWith(".html")) {
            return "text/html; charset=utf-8";
        }
        if (lower.endsWith(".css")) {
            return "text/css; charset=utf-8";
        }
        if (lower.endsWith(".js")) {
            return "application/javascript; charset=utf-8";
        }
        return "application/octet-stream";
    }

    private static String readBody(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        byte[] buffer = new byte[8192];
        java.io.ByteArrayOutputStream output = new java.io.ByteArrayOutputStream();
        int read;
        while ((read = is.read(buffer)) != -1) {
            output.write(buffer, 0, read);
        }
        return new String(output.toByteArray(), StandardCharsets.UTF_8);
    }

    private static void sendJson(HttpExchange exchange, int code, String body) throws IOException {
        sendBytes(exchange, code, "application/json; charset=utf-8", body.getBytes(StandardCharsets.UTF_8));
    }

    private static void sendText(HttpExchange exchange, int code, String body) throws IOException {
        sendBytes(exchange, code, "text/plain; charset=utf-8", body.getBytes(StandardCharsets.UTF_8));
    }

    private static void sendBytes(HttpExchange exchange, int code, String type, byte[] data) throws IOException {
        addCors(exchange);
        exchange.getResponseHeaders().set("Content-Type", type);
        exchange.sendResponseHeaders(code, data.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(data);
        }
    }

    private static void sendOptions(HttpExchange exchange) throws IOException {
        addCors(exchange);
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, PATCH, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        exchange.sendResponseHeaders(204, -1);
    }

    private static void addCors(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Credentials", "true");
    }
}

