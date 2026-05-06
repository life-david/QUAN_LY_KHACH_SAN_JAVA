package project;


import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;
import project.dao.*;
import project.model.*;

public class Main {

    private static User loggedUser = null;
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            if (loggedUser == null) {
                showLoginMenu();
            } else {
                if (loggedUser.getType().equals("admin")) {
                    showAdminMenu();
                } else {
                    showCustomerMenu();
                }
            }
        }
    }


    // Tiến độ usecase 
 //ok        //1. login(toi) - th test phia khach - khach/khach , nếu là "qtv" thì login bằng t mặc định "admin/admin123" xem dc tt đăng nhập và tt khách
 //ok        //2. craete acc cho khách (toi) - xong
 //ok        //3. qlkhach(toi) RUD -  là qtv có quyền RUD 
 //ok        //4. qlnhanvien (nhất) - CRUD  - qtv có quyền CRUD 
 //ok        //5. qldichvu CRUD (đạt) - cái này là qtv có quyền CRUD  
 //ok        //6. đặt thêm dichvu (đạt) - ok - phiá khách
 //ok        //7. ql typeroom (hùng) - ok
 //ok        //8. qldsphong  (hung) - bug
 //ok        //9. ql dặt phòng phía khách hàng (Hùng) - ok
 //ok        //10. ql hóa đơn CRUD (nhất) - ok
 //ok        //11. đánh giá trải nghiệm (nhất) - ok
 //ok        //12. thống kê doanh thu (tạm tính khi đã xuất hóa đơn) (dat)- ok




    //  MENU ĐĂNG NHẬP & ĐĂNG KÝ     //cái này ok rồi , khi run file sẽ hiển thị đầu tiên
    private static void showLoginMenu() {
        while (true) {
            System.out.println("╔═══════════════════════════════════════════════╗");
            System.out.println("║          HỆ THỐNG ĐẶT PHÒNG KHÁCH SẠN         ║");
            System.out.println("╠═══════════════════════════════════════════════╣");
            System.out.println("║          1. Đăng nhập                         ║");
            System.out.println("║          2. Đăng Ký tài khoản                 ║");
            System.out.println("║          0. Đăng xuất                         ║");
            System.out.println("╚═══════════════════════════════════════════════╝");
           
            System.out.print("=> Xin mời bạn nhập lựa chọn: ");
            int choice = getIntInput();
            switch (choice) {
                case 1:
                    doLogin();
                    return;
                case 2:
                    registerCustomer();
                    break;
                case 0:
                    System.exit(0);
                default:
                    System.out.println("---ERROR-- Lựa chọn không hợp lệ! --ERROR---");
            }
        }
    }
    private static void doLogin() {
      
        System.out.println("╔════════════════════════════════╗");
        System.out.println("║            ĐĂNG NHẬP           ║");
        System.out.println("╚════════════════════════════════╝");
        System.out.print("Tên đăng nhập: ");
        String username = sc.nextLine();
        System.out.print("Mật khẩu: ");
        String password = sc.nextLine();
        User user = new UserDAO().login(username, password);
        if (user != null) {
            loggedUser = user;
            System.out.println("Đăng nhập thành công! Xin chào " + user.getFullName());
        } else {
            System.out.println("---ERROR-- Sai tên đăng nhập hoặc mật khẩu! --ERROR--");
        }
    }
    private static void registerCustomer() {
        System.out.println("\n===== ĐĂNG KÝ TÀI KHOẢN KHÁCH HÀNG =====");
        System.out.print("Tên đăng nhập: ");
        String username = sc.nextLine();
        System.out.print("Mật khẩu: ");
        String password = sc.nextLine();
        System.out.print("Họ và tên: ");
        String fullName = sc.nextLine();
        System.out.print("Email: ");
        String email = sc.nextLine();
        System.out.print("Số điện thoại: ");
        String phone = sc.nextLine();
        System.out.print("Địa chỉ: ");
        String address = sc.nextLine();

        boolean ok = new UserDAO().registerCustomer(username, password, fullName, email, phone, address); // gọi hàm đăng ký trong UserDAO
        if (ok) {
            System.out.println("Đăng ký thành công! Vui lòng đăng nhập.");
        } else {
            System.out.println("---ERROR-- Sai tên đăng nhập hoặc mật khẩu! --ERROR--");
        }
    }
    
    // ========== MENU của quản trị viên ==========   
    private static void showAdminMenu() {
        while (true) {
            System.out.println("╔═══════════════════════════════════════════════╗");
            System.out.println("║                MENU QUẢN TRỊ                  ║");
            System.out.println("╠═══════════════════════════════════════════════╣");
            System.out.println("║ 1. Quản lý nhân viên (CRUD)                   ║");  // ok
            System.out.println("║ 2. Quản lý loại phòng (CRUD)                  ║");  // ok
            System.out.println("║ 3. Quản lý dịch vụ (CRUD)                     ║");  // ok
            System.out.println("║ 4. Xem tất cả đặt phòng/dịch vụ               ║");  // chưa
            System.out.println("║ 5. Xem tất cả hóa đơn                         ║");  // ok
            System.out.println("║ 6. Quản lý khách hàng (RUD)                   ║");  // ok
            System.out.println("║ 7. Xem tất cả đánh giá (R)                    ║");  // ok
            System.out.println("║ 8. Thống kê doanh thu (R)                     ║");  // ok
            System.out.println("║ 0. Đăng xuất                                  ║");  // ok
            System.out.println("╚═══════════════════════════════════════════════╝");
            System.out.print( "=> Nhập lựa chọn: ");
            int choice = getIntInput();
            switch (choice) {
                case 1: manageStaff(); break;
                case 2: manageRoomType(); break;
                case 3: manageService(); break;
                case 4: System.out.println("Xin lỗi bạn code đang bug"); break;
                case 5: manageInvoices(); break;
                case 6: manageCustomers(); break;
                case 7: viewAllReviewsAdmin(); break;
                case 8: viewRevenueStatistics(); break;
                case 0: loggedUser = null; System.out.println("=> Đã đăng xuất khỏi hệ thống"); return;
                default: System.out.println("---ERROR-- Lựa chọn không hợp lệ! --ERROR---");
            }
        }
    }
    // ==========Quản lý loại phòng (CRUD) admin- OK============ 
    private static void manageRoomType() {
        RoomTypeDAO dao = new RoomTypeDAO();
        while (true) {
            System.out.println("╔═════════════════════════════════════╗");
            System.out.println("║          QUẢN LÝ LOẠI PHÒNG         ║");
            System.out.println("╠═════════════════════════════════════╣");
            System.out.println("║        1. Thêm loại phòng           ║");
            System.out.println("║        2. Danh sách loại phòng      ║");
            System.out.println("║        3. Cập nhật loại phòng       ║");
            System.out.println("║        4. Xóa loại phòng            ║");
            System.out.println("║        0. Quay lại                  ║");
            System.out.println("╚═════════════════════════════════════╝");
           
            System.out.print("=> Chọn: ");
            int choice = getIntInput();
            switch (choice) {
                case 1: createRoomType(dao);break;
                case 2: listRoomType(dao); break;
                case 3: updateRoomType(dao); break;
                case 4: deleteRoomType(dao); break;
                case 0: return;
                default: System.out.println("---ERROR-- Lựa chọn không hợp lệ! --ERROR---");
            }
        }
    }
    private static void createRoomType(RoomTypeDAO dao) {
        System.out.print("Tên loại phòng: ");
        String name = sc.nextLine();
        System.out.print("Sức chứa: ");
        int capacity = getIntInput();
        System.out.print("Giá mỗi ngày: ");
        double price = Double.parseDouble(sc.nextLine());
        System.out.print("Mô tả: ");
        String desc = sc.nextLine();
        RoomType rt = new RoomType(0, name, capacity, price, desc);
        boolean ok = dao.addRoomType(rt);
        System.out.println(ok ? "Thêm loại phòng thành công!" : "Thêm loại phòng thất bại.");
    }
    private static void listRoomType(RoomTypeDAO dao) {
        List<RoomType> list = dao.getAllRoomTypes();
        if (list.isEmpty()) {
            System.out.println("Danh sách loại phòng trống! ");
            return;
        }
        System.out.println("\n====================================================================================================================");
        System.out.printf("%-5s %-5s %-22s %-10s %-30s %-37s%n", "STT","ID", "Tên loại phòng", "Sức chứa", "Giá mỗi ngày (VNĐ)", "Mô tả","ID");
        System.out.println("--------------------------------------------------------------------------------------------------------------------");
        int index = 1; // Biến đếm số thứ tự
        for (RoomType rt : list) {
            System.out.printf("%-5d %-5s %-25s %-10d %-20.2f %-45s%n",
                index++,rt.getId(),rt.getName(), rt.getCapacity(), rt.getPricePerDay(), rt.getDescription());
        }
        System.out.println("====================================================================================================================");
    }
    private static void updateRoomType(RoomTypeDAO dao) {
        System.out.print("Nhập ID loại phòng cần sửa: ");
        int id = getIntInput();
        RoomType rt = dao.getRoomTypeById(id);
        if (rt == null) {
            System.out.println("Không tìm thấy loại phòng với ID này.");
            return;
        }
        System.out.print("Tên loại phòng mới (bỏ trống nếu giữ nguyên): ");
        String name = sc.nextLine();
        if (name.trim().isEmpty()) name = rt.getName();
        System.out.print("Sức chứa mới (bỏ trống nếu giữ nguyên): ");
        String capStr = sc.nextLine();
        int capacity = capStr.trim().isEmpty() ? rt.getCapacity() : Integer.parseInt(capStr);
        System.out.print("Giá mỗi ngày mới (bỏ trống nếu giữ nguyên): ");
        String priceStr = sc.nextLine();
        double price = priceStr.trim().isEmpty() ? rt.getPricePerDay() : Double.parseDouble(priceStr);
        System.out.print("Mô tả mới (bỏ trống nếu giữ nguyên): ");
        String desc = sc.nextLine();
        if (desc.trim().isEmpty()) desc = rt.getDescription();
        RoomType updated = new RoomType(id, name, capacity, price, desc);
        boolean ok = dao.updateRoomType(updated.getId(), updated.getName(), updated.getCapacity(), updated.getPricePerDay(), updated.getDescription());
        System.out.println(ok ? "Cập nhật loại phòng thành công!" : "Cập nhật loại phòng thất bại.");
    }
    private static void deleteRoomType(RoomTypeDAO dao) {
        System.out.print("Nhập ID loại phòng cần xóa: ");
        int id = getIntInput();
        System.out.print("Bạn có chắc chắn xóa? (y/n): ");
        String confirm = sc.nextLine();
        if (confirm.equalsIgnoreCase("y")) {
            boolean ok = dao.deleteRoomType(id);
            System.out.println(ok ? "Xóa loại phòng thành công!" : "Xóa loại phòng thất bại (có thể không tìm thấy).");
        } else {
            System.out.println("Hủy xóa.");
        }
    }

    //=========== Quan li dich vu CRUD admin ===========
    private static void manageService() {
        ServiceDAO dao = new ServiceDAO();
        while (true) {
            System.out.println("╔═════════════════════════════════════╗");
            System.out.println("║           QUẢN LÝ DỊCH VỤ           ║");
            System.out.println("╠═════════════════════════════════════╣");
            System.out.println("║   1. Thêm dịch vụ                   ║");
            System.out.println("║   2. Hiển thị danh sách dịch vụ     ║");
            System.out.println("║   3. Cập nhật dịch vụ               ║");
            System.out.println("║   4. Xóa dịch vụ                    ║");
            System.out.println("║   0. Quay lại                       ║");
            System.out.println("╚═════════════════════════════════════╝");
            System.out.print("=> Chọn: ");
            int choice = getIntInput();
            switch (choice) {
                case 1: createService(dao); break;
                case 2: listServices(dao); break;
                case 3: updateServiceEntry(dao); break;
                case 4: deleteServiceEntry(dao); break;
                case 0: return;
                default: System.out.println("---ERROR-- Lựa chọn không hợp lệ! --ERROR---");
            }
        }
    }
    private static void createService(ServiceDAO dao) {
        System.out.print("Tên dịch vụ: ");
        String service_name = sc.nextLine();
        System.out.print("Loại: ");
        String type = sc.nextLine();
        System.out.print("Giá: ");
        double price = Double.parseDouble(sc.nextLine());
        System.out.print("Đơn vị: ");
        String unit = sc.nextLine();
        System.out.print("Số lượng: ");
        int capacity = getIntInput();
        System.out.print("Level (Standard/Gold/Platinum, để trống = Standard): ");
        String level = normalizeServiceLevel(sc.nextLine());
        Service service = new Service(0, service_name, type, price, unit, capacity, level);
        boolean ok = dao.addService(service);
        System.out.println(ok ? "Thêm dịch vụ thành công!" : "Thêm dịch vụ thất bại.");
    }
    private static void listServices(ServiceDAO dao) {
        List<Service> services = dao.getAllServices();
        if (services.isEmpty()) {
            System.out.println("Danh sách dịch vụ trống!");
            return;
        }
    
        System.out.println("\n====================================================================================================================");
        System.out.printf("%-5s %-8s %-20s %-20s %-10s %-10s %-10s %-12s%n",
                "STT", "ID", "Tên dịch vụ", "Loại", "Giá", "Đơn vị", "Số lượng", "Level");
        System.out.println("--------------------------------------------------------------------------------------------------------------------");
        int index = 1;
        for (Service service : services) {
            System.out.printf("%-5d %-8d %-20s %-20s %-10.2f %-10s %-10d %-12s%n",
                index++,
                service.getId(),
                service.getService_name(),
                service.getType(), 
                service.getPrice(),
                service.getUnit(),
                service.getCapacity(),
                service.getLevel()
            );
        }
        System.out.println("====================================================================================================================");
    }
    private static void updateServiceEntry(ServiceDAO dao) {
        System.out.print("Nhập ID dịch vụ cần cập nhật: ");
        int id = getIntInput();
        System.out.print("Tên dịch vụ mới: ");
        String service_name = sc.nextLine();
        System.out.print("Loại mới: ");
        String type = sc.nextLine();
        System.out.print("Giá mới: ");
        double price = Double.parseDouble(sc.nextLine());
        System.out.print("Đơn vị mới: ");
        String unit = sc.nextLine();
        System.out.print("Số lượng mới: ");
        int capacity = Integer.parseInt(sc.nextLine());
        System.out.print("Level mới (Standard/Gold/Platinum, để trống = Standard): ");
        String level = normalizeServiceLevel(sc.nextLine());

        Service service = new Service(id, service_name, type, price, unit, capacity, level);
        if (dao.updateService(service)) {
            System.out.println("Cap nhat dich vu thanh cong!");
        } else {
            System.out.println("Cap nhat dich vu that bai!");
        }
    }
    private static void deleteServiceEntry(ServiceDAO dao) {
        List<Service> services = dao.getAllServices();
        if (services.isEmpty()) {
            System.out.println("Danh sách dịch vụ trống, không thể xóa.");
            return;
        }

        listServices(dao);
        System.out.print("Nhập STT dịch vụ cần xóa: ");
        int stt = getIntInput();
        if (stt < 1 || stt > services.size()) {
            System.out.println("STT không hợp lệ.");
            return;
        }

        int id = services.get(stt - 1).getId();
        System.out.print("Bạn có chắc chắn xóa? (y/n): ");
        String confirm = sc.nextLine();
        if (confirm.equalsIgnoreCase("y")) {
            boolean ok = dao.deleteService(id);
            System.out.println(ok ? "Xóa dịch vụ thành công!" : "Xóa dịch vụ thất bại (có thể không tìm thấy).");
        } else {
            System.out.println("Hủy xóa.");
        }
    }
    
    // ========== MENU QUẢN LÝ DANH SÁCH KHÁCH HÀNG quyền (ADMIN) ==========
    private static void manageCustomers() {
        CustomerDAO dao = new CustomerDAO();
        while (true) {
            System.out.println("╔═════════════════════════════════════╗");
            System.out.println("║          QUẢN LÝ NGƯỜI DÙNG         ║");
            System.out.println("╠═════════════════════════════════════╣");
            System.out.println("║        1. Xem danh sách user        ║");
            System.out.println("║        2. Cập nhật thông tin        ║");
            System.out.println("║        3. Xóa user                  ║");
            System.out.println("║        0. Quay lại                  ║");
            System.out.println("╚═════════════════════════════════════╝");
            System.out.print("=> Chọn: ");
            int choice = getIntInput();
            switch (choice) {
                case 1: listCustomers(dao); break;
                case 2: updateCustomer(dao); break;
                case 3: deleteCustomer(dao); break;
                case 0: return;
                default: System.out.println("---ERROR-- Lựa chọn không hợp lệ! --ERROR---");
            }
        }
    }
    private static void listCustomers(CustomerDAO dao) {
        List<CustomerWithUser> list = dao.getAllCustomersWithUser();
        if (list.isEmpty()) {
            System.out.println("Danh sách khách hàng trống! ");
            return;
        }
        System.out.println("\n=========================================================================================================================================================");
        System.out.printf("%-5s %-8s %-18s %-25s %-25s %-12s %-15s %-15s %-20s%n",
            "STT", "UserID", "Username", "Họ tên", "Email", "Điện thoại", "Địa chỉ", "Hạng TV", "Ngày tạo");
        System.out.println("---------------------------------------------------------------------------------------------------------------------------------------------------------");
        int index = 1; // Biến đếm số thứ tự
        for (CustomerWithUser c : list) {
            System.out.printf("%-5d %-8d %-18s %-25s %-25s %-12s %-15s %-15s %-20s%n",
                index++, c.getUserId(), c.getUsername(), c.getFullName(), c.getEmail(), c.getPhone(),
                c.getAddress(), c.getMembershipLevel(), c.getCreatedAt());
        }
        System.out.println("=========================================================================================================================================================");
    }
    private static void updateCustomer(CustomerDAO dao) {
        System.out.print("Nhập User ID của khách hàng cần sửa: ");
        int userId = getIntInput();
        Customer c = dao.getCustomerByUserId(userId);
        if (c == null) {
            System.out.println("Không tìm thấy khách hàng với User ID này.");
            return;
        }
        System.out.print("Địa chỉ mới (bỏ trống nếu giữ nguyên): ");
        String addr = sc.nextLine();
        if (addr.trim().isEmpty()) addr = c.getAddress();
        System.out.print("Hạng thành viên mới (Standard/Gold/Platinum, bỏ trống nếu giữ): ");
        String level = sc.nextLine();
        if (level.trim().isEmpty()) level = c.getMembershipLevel();
        boolean ok = dao.updateCustomer(c.getId(), addr, level);
        System.out.println(ok ? "Cập nhật thành công!" : "Cập nhật thất bại.");
    }
    private static void deleteCustomer(CustomerDAO dao) {
        System.out.print("Nhập User ID của khách hàng cần xóa: ");
        int userId = getIntInput();
        System.out.print("Bạn có chắc chắn xóa? (y/n): ");
        String confirm = sc.nextLine();
        if (confirm.equalsIgnoreCase("y")) {
            boolean ok = dao.deleteCustomerByUserId(userId);
            System.out.println(ok ? "Xóa thành công!" : "Xóa thất bại (có thể không tìm thấy).");
        } else {
            System.out.println("Hủy xóa.");
        }
    }

    // ========== MENU Lựa chọn của KHÁCH HÀNG quyền khách ==========
    private static void showCustomerMenu() {
        RoomTypeDAO roomTypeDAO = new RoomTypeDAO();
        CustomerDAO customerDAO = new CustomerDAO();
        while (true) {
            Customer customer = customerDAO.getCustomerByUserId(loggedUser.getId());
            String membershipLevel = customer != null
                ? normalizeServiceLevel(customer.getMembershipLevel())
                : "Standard";
                System.out.println("╔═══════════════════════════════════════════════╗");
                System.out.println("║               MENU KHÁCH HÀNG                 ║");
                System.out.println("╠═══════════════════════════════════════════════╣");
                System.out.printf("║ %-46s║\n", "Tên người dùng: " + loggedUser.getFullName());
                System.out.printf("║ %-46s║\n", "ID của bạn là: " + loggedUser.getId());
                System.out.printf("║ %-46s║\n", "Hạng thành viên: " + membershipLevel);
                System.out.println("╠═══════════════════════════════════════════════╣");
                System.out.println("║ 1. Xem loại phòng                             ║");
                System.out.println("║ 2. Đặt phòng (CRUD)                           ║");
                System.out.println("║ 3. Đặt dịch vụ (thêm/xóa)                     ║");
                System.out.println("║ 4. Xem hóa đơn của tôi                        ║");
                System.out.println("║ 5. Đánh giá trải nghiệm                       ║");
                System.out.println("║ 0. Đăng xuất                                  ║");
                System.out.println("╚═══════════════════════════════════════════════╝");
            System.out.print("=> Chọn: ");
            int choice = getIntInput();
            switch (choice) {
                case 1:
                    listRoomType(roomTypeDAO);                    
                    break;
                case 2:
                    manageBookingRoom();
                    break;
                case 3:
                    manageBookingService();
                    break;
                case 4:
                    manageCustomerInvoices();
                    break;
                case 5:
                    if (hasAnyPaidInvoice(loggedUser.getId())) {
                        manageReviews();
                    } else {
                        System.out.println("Bạn chỉ có thể vào quản lý đánh giá sau khi đã thanh toán ít nhất 1 hóa đơn.");
                    }
                    break;
                case 0:
                    System.out.println("Đã đăng xuất.");
                    loggedUser = null; 
                    showLoginMenu(); 
                    return; 
                default:
                    System.out.println("Lựa chọn không hợp lệ!");
            }
        }
    }
    // ========= Quản lí đặt phòng phía khách hàng ========
    private static void manageBookingRoom() {
        RoomTypeDAO roomTypeDAO = new RoomTypeDAO();
        BookingRoomDAO bookingRoomDAO = new BookingRoomDAO();
        while (true) {
            System.out.println("╔═════════════════════════════════════╗");
            System.out.println("║          QUẢN LÝ ĐẶT PHÒNG          ║");
            System.out.println("╠═════════════════════════════════════╣");
            System.out.println("║        1. Xem list phòng            ║");
            System.out.println("║        2. Tạo đặt phòng             ║");
            System.out.println("║        3. Xem lịch sử đặt phòng     ║");
            System.out.println("║        4. Sửa đặt phòng             ║");
            System.out.println("║        5. Xóa đặt phòng             ║");
            System.out.println("║        0. Quay lại                  ║");
            System.out.println("╚═════════════════════════════════════╝");
            System.out.print("=> Chọn: ");
            int choice = getIntInput();
            switch (choice) {
                case 1:
                    listRoomType(roomTypeDAO);
                    break;
                case 2:
                    taoDatPhong(roomTypeDAO, bookingRoomDAO);
                    break;
                case 3:
                    xemLaiDatPhong(bookingRoomDAO, roomTypeDAO);
                    break;
                case 4:
                    suaDatPhong(bookingRoomDAO);
                    break;
                case 5:
                    xoaDatPhong(bookingRoomDAO);
                    break;
                case 0:
                    return;
                default:
                    System.out.println("--ERROR-Lựa chọn không hợp lệ!");
            }
        }
    }
    private static void taoDatPhong(RoomTypeDAO roomTypeDAO, BookingRoomDAO bookingRoomDAO) {
        System.out.print("Nhập ID loại phòng muốn đặt: ");
        int roomtypeId = getIntInput();
        RoomType roomType = roomTypeDAO.getRoomTypeById(roomtypeId);
        if (roomType == null) {
            System.out.println("Không tìm thấy loại phòng với ID này.");
            return;
        }
    
        LocalDate checkInDate = readDateInput("Nhập ngày nhận phòng (YYYY-MM-DD): ");
        if (checkInDate == null) {
            return;
        }
        LocalDate checkOutDate = readDateInput("Nhập ngày trả phòng (YYYY-MM-DD): ");
        if (checkOutDate == null) {
            return;
        }
        if (!checkOutDate.isAfter(checkInDate)) {
            System.out.println("Ngày trả phòng phải sau ngày nhận phòng.");
            return;
        }
    
        boolean success = bookingRoomDAO.createBookingRoom(
                loggedUser.getId(),
                roomtypeId,
                checkInDate.toString(),
                checkOutDate.toString());
        System.out.println(success ? "Đặt phòng thành công!" : "Đặt phòng thất bại.");
    }
    private static void xemLaiDatPhong(BookingRoomDAO bookingRoomDAO, RoomTypeDAO roomTypeDAO) {
        List<BookingRoom> bookings = bookingRoomDAO.getBookingsByUserId(loggedUser.getId());
        if (bookings.isEmpty()) {
            System.out.println("Bạn chưa có đặt phòng nào.");
            return;
        }
    
        System.out.println("\n=================================================================================================");
        System.out.printf("%-10s %-20s %-15s %-15s %-20s %-15s%n", "ID", "Loại phòng", "Nhận phòng", "Trả phòng", "Ngày tạo", "Tổng tiền");
        System.out.println("-------------------------------------------------------------------------------------------------");
        for (BookingRoom booking : bookings) {
            RoomType roomType = roomTypeDAO.getRoomTypeById(booking.getRoomtypeId());
            if (roomType == null) {
                System.out.printf("%-10d %-20s %-15s %-15s %-20s %-15s%n",
                    booking.getId(),
                    "Không xác định",
                    booking.getCheckInDate(),
                    booking.getCheckOutDate(),
                    booking.getCreateAt(),
                    "Không xác định"
                );
                continue;
            }
    
            // Tính số ngày ở
            long days = ChronoUnit.DAYS.between(LocalDate.parse(booking.getCheckInDate()), LocalDate.parse(booking.getCheckOutDate()));
            double totalPrice = roomType.getPricePerDay() * days;
    
            System.out.printf("%-10d %-20s %-15s %-15s %-20s %-15.2f%n",
                booking.getId(),
                roomType.getName(),
                booking.getCheckInDate(),
                booking.getCheckOutDate(),
                booking.getCreateAt(),
                totalPrice
            );
        }
        System.out.println("=================================================================================================");
    }
    private static void suaDatPhong(BookingRoomDAO bookingRoomDAO) {
        System.out.print("Nhập ID đặt phòng cần sửa: ");
        int bookingId = getIntInput();
        LocalDate checkInDate = readDateInput("Nhập ngày nhận phòng mới (YYYY-MM-DD): ");
        if (checkInDate == null) {
            return;
        }
        LocalDate checkOutDate = readDateInput("Nhập ngày trả phòng mới (YYYY-MM-DD): ");
        if (checkOutDate == null) {
            return;
        }
        if (!checkOutDate.isAfter(checkInDate)) {
            System.out.println("Ngày trả phòng phải sau ngày nhận phòng.");
            return;
        }
    
        boolean success = bookingRoomDAO.updateBookingRoom(
                bookingId,
                checkInDate.toString(),
                checkOutDate.toString());
        System.out.println(success ? "Cập nhật đặt phòng thành công!" : "Cập nhật đặt phòng thất bại.");
    }
    private static void xoaDatPhong(BookingRoomDAO bookingRoomDAO) {
        System.out.print("Nhập ID đặt phòng cần xóa: ");
        int bookingId = getIntInput();
    
        boolean success = bookingRoomDAO.deleteBookingRoom(bookingId);
        System.out.println(success ? "Xóa đặt phòng thành công!" : "Xóa đặt phòng thất bại.");
    }
    
    // ========= Quản lí đặt dịch vụ của khách hàng (thêm/xóa) ==========
    private static void manageBookingService() {
        ServiceDAO serviceDAO = new ServiceDAO();
        BookingServiceDAO bookingServiceDAO = new BookingServiceDAO();
        while (true) {
            System.out.println("╔═════════════════════════════════════╗");
            System.out.println("║            ĐẶT DỊCH VỤ              ║");
            System.out.println("╠═════════════════════════════════════╣");
            System.out.println("║ 1. Xem danh sách dịch vụ hiện có    ║");
            System.out.println("║ 2. Thêm dịch vụ vào danh sách đặt   ║");
            System.out.println("║ 3. Xem danh sách dịch vụ đã đặt     ║");
            System.out.println("║ 4. Xóa dịch vụ khỏi danh sách đặt   ║");
            System.out.println("║ 0. Quay lại                         ║");
            System.out.println("╚═════════════════════════════════════╝");
            System.out.print("=> Chọn: ");
            int choice = getIntInput();
            switch (choice) {
                case 1:
                    listServices(serviceDAO);
                    break;
                case 2:
                    addServiceToBooking(serviceDAO, bookingServiceDAO);
                    break;
                case 3:
                    viewBookedServices(bookingServiceDAO);
                    break;
                case 4:
                    removeServiceFromBooking(bookingServiceDAO); 
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ!");
            }
        }
    }
    private static void addServiceToBooking(ServiceDAO serviceDAO, BookingServiceDAO bookingServiceDAO) {
        System.out.print("Nhập ID dịch vụ muốn thêm: ");
        int serviceId = getIntInput();
        Service service = serviceDAO.getServiceById(serviceId);
        if (service == null) {
            System.out.println("Không tìm thấy dịch vụ với ID này.");
            return;
        }
        
        // Kiểm tra bậc hạng thành viên
        CustomerDAO customerDAO = new CustomerDAO();
        Customer customer = customerDAO.getCustomerByUserId(loggedUser.getId());
        if (customer == null) {
            System.out.println("Không tìm thấy thông tin khách hàng.");
            return;
        }
        
        // So sánh mức dịch vụ với bậc hạng thành viên
        if (!canAccessServiceLevel(service.getLevel(), customer.getMembershipLevel())) {
            String normalizedServiceLevel = normalizeServiceLevel(service.getLevel());
            String normalizedCustomerLevel = normalizeServiceLevel(customer.getMembershipLevel());
            System.out.println("Không đủ hạng để dùng dịch vụ này. Dịch vụ yêu cầu: "
                    + normalizedServiceLevel + " | Hạng hiện tại của bạn: " + normalizedCustomerLevel);
            return;
        }
        
        System.out.print("Nhập số lượng muốn đặt: ");
        int quantity = getIntInput();
        if (quantity <= 0 || quantity > service.getCapacity()) {
            System.out.println("Số lượng không hợp lệ hoặc vượt quá số lượng có sẵn.");
            return;
        }
        // Tính tổng tiền cho dịch vụ vừa đặt
        double totalPrice = service.getPrice() * quantity;
        // Thêm vào bảng booking_service
        boolean success = bookingServiceDAO.addBookingService(loggedUser.getId(), serviceId, quantity);
        if (success) {
            // Giảm số lượng còn lại trong bảng services
            serviceDAO.updateServiceQuantity(serviceId, service.getCapacity() - quantity);
            System.out.println("Thêm dịch vụ vào danh sách đặt thành công!");
            System.out.printf("Tổng tiền cho dịch vụ vừa đặt: %.2f VND%n", totalPrice);
        } else {
            System.out.println("Thêm dịch vụ vào danh sách đặt thất bại.");
        }
    }
    private static void viewBookedServices(BookingServiceDAO bookingServiceDAO) {
        List<BookingService> bookedServices = bookingServiceDAO.getBookedServicesByUserId(loggedUser.getId());
        if (bookedServices.isEmpty()) {
            System.out.println("Bạn chưa đặt dịch vụ nào.");
            return;
        }
    
        System.out.println("\n=================================================================================================");
        System.out.printf("%-5s %-8s %-20s %-10s %-15s %-15s %-20s%n",
                "STT", "ID", "Tên dịch vụ", "Số lượng", "Đơn giá", "Tổng tiền", "Thời gian đặt");
        System.out.println("-------------------------------------------------------------------------------------------------");
        double grandTotal = 0;
        int stt = 1;
        for (BookingService bs : bookedServices) {
            double totalPrice = bs.getGia() * bs.getQuantity(); // Tính tổng tiền cho từng dịch vụ
            System.out.printf("%-5d %-8d %-20s %-10d %-15.2f %-15.2f %-20s%n",
                stt++,
                bs.getServiceId(),
                bs.getServiceName(),
                bs.getQuantity(),
                bs.getGia(),
                totalPrice,
                bs.getCreateAt() // Hiển thị ngày tạo
            );
            grandTotal += totalPrice; // Cộng dồn tổng tiền
        }
        System.out.println("=================================================================================================");
        System.out.printf("Tổng tiền tất cả dịch vụ: %.2f VND%n", grandTotal);
    }
    private static void removeServiceFromBooking(BookingServiceDAO bookingServiceDAO) {
        List<BookingService> bookedServices = bookingServiceDAO.getBookedServicesByUserId(loggedUser.getId());
        if (bookedServices.isEmpty()) {
            System.out.println("Bạn chưa đặt dịch vụ nào để xóa.");
            return;
        }

        viewBookedServices(bookingServiceDAO);
        System.out.print("Nhập STT dịch vụ đặt muốn xóa: ");
        int stt = getIntInput();
        if (stt < 1 || stt > bookedServices.size()) {
            System.out.println("STT không hợp lệ.");
            return;
        }

        int bookingServiceId = bookedServices.get(stt - 1).getBookingServiceId();
        boolean success = bookingServiceDAO.removeBookingServiceById(loggedUser.getId(), bookingServiceId);
        if (success) {
            System.out.println("Xóa dịch vụ khỏi danh sách đặt thành công!");
        } else {
            System.out.println("Xóa dịch vụ khỏi danh sách đặt thất bại.");
        }
    }
    
    // ========== QUẢN LÝ NHÂN VIÊN quyền admin (GIỮ NGUYÊN) ==========
    private static void manageStaff() {
        StaffDAO dao = new StaffDAO();
        while (true) {
            System.out.println("╔═════════════════════════════════════╗");
            System.out.println("║          QUẢN LÝ NHÂN VIÊN          ║");
            System.out.println("╠═════════════════════════════════════╣");
            System.out.println("║        1. Thêm nhân viên            ║");
            System.out.println("║        2. Hiển thị danh sách        ║");
            System.out.println("║        3. Cập nhật                  ║");
            System.out.println("║        4. Xóa nhân viên             ║");
            System.out.println("║        0. Quay lại                  ║");
            System.out.println("╚═════════════════════════════════════╝");
            System.out.print("=> Chọn: ");
            int choice = getIntInput();
            switch (choice) {
                case 1: addStaff(sc, dao); break;
                case 2: showStaff(dao); break;
                case 3: updateStaff(sc, dao); break;
                case 4: deleteStaff(dao); break;
                case 0: return;
                default: System.out.println("--ERROR--Lựa chọn không hợp lệ!");
            }
        }
    }
    private static void addStaff(Scanner sc, StaffDAO dao) {
        System.out.print("Tên: ");
        String name = sc.nextLine();
        System.out.print("Năm sinh: ");
        int year = getIntInput();
        System.out.print("SĐT: ");
        String phone = sc.nextLine();
        System.out.print("Email: ");
        String email = sc.nextLine();
        System.out.print("Vị trí: ");
        String position = sc.nextLine();
        Staff staff = new Staff(0, name, year, phone, email, position);
        dao.addStaff(staff);
    }
    private static void showStaff(StaffDAO dao) {
        var list = dao.getAll();
        if (list.isEmpty()) {
            System.out.println("Danh sách nhân viên trống.");
        } else {
            System.out.println("\n====================================================================================================================");
            System.out.printf("%-5s %-8s %-25s %-10s %-15s %-30s %-20s%n",
                    "STT", "ID", "Tên", "Năm sinh", "SĐT", "Email", "Vị trí");
            System.out.println("--------------------------------------------------------------------------------------------------------------------");
            int index = 1;
            for (Staff staff : list) {
                System.out.printf("%-5d %-8d %-25s %-10d %-15s %-30s %-20s%n",
                        index++, staff.id, staff.name, staff.year, staff.phone, staff.email, staff.position);
            }
            System.out.println("====================================================================================================================");
        }
    }
    private static void updateStaff(Scanner sc, StaffDAO dao) {
        System.out.print("ID cần sửa: ");
        int id = getIntInput();
        System.out.print("Tên mới: ");
        String name = sc.nextLine();
        System.out.print("Năm sinh mới: ");
        int year = getIntInput();
        System.out.print("SĐT mới: ");
        String phone = sc.nextLine();
        System.out.print("Email mới: ");
        String email = sc.nextLine();
        System.out.print("Vị trí mới: ");
        String position = sc.nextLine();
        Staff staff = new Staff(id, name, year, phone, email, position);
        dao.updateStaff(staff);
    }
    private static void deleteStaff(StaffDAO dao) {
        System.out.print("ID cần xóa: ");
        int id = getIntInput();
        dao.deleteStaff(id);
    }
  // menu đánh giá trải nghiệm  của khách
    private static void manageReviews() {
        ReviewDAO reviewDAO = new ReviewDAO();
        BookingRoomDAO bookingRoomDAO = new BookingRoomDAO();
        InvoiceDAO invoiceDAO = new InvoiceDAO();
        while (true) {
            System.out.println("╔═════════════════════════════════════╗");
            System.out.println("║         ĐÁNH GIÁ TRẢI NGHIỆM        ║");
            System.out.println("╠═════════════════════════════════════╣");
            System.out.println("║        1. Thêm đánh giá             ║");
            System.out.println("║        2. Sửa đánh giá              ║");
            System.out.println("║        3. Xem đánh giá của tôi      ║");
            System.out.println("║        4. Xóa đánh giá              ║");
            System.out.println("║        0. Quay lại                  ║");
            System.out.println("╚═════════════════════════════════════╝");
            System.out.print("=> Chọn: ");
            int choice = getIntInput();
            switch (choice) {
                case 1: addReview(reviewDAO, bookingRoomDAO, invoiceDAO); break;
                case 3: viewMyReviews(reviewDAO); break;
                case 2: updateReview(reviewDAO); break;
                case 4: deleteReview(reviewDAO); break;
                case 0: return;
                default: System.out.println("--ERROR--Lựa chọn không hợp lệ!");
            }
        }
    }

    private static void addReview(ReviewDAO reviewDAO, BookingRoomDAO bookingRoomDAO, InvoiceDAO invoiceDAO) {
        List<BookingRoom> bookings = bookingRoomDAO.getBookingsByUserId(loggedUser.getId());
        if (bookings.isEmpty()) {
            System.out.println("Bạn chưa có đặt phòng nào.");
            return;
        }

        System.out.println("\n--- Danh sách phòng đã đặt ---");
        for (int i = 0; i < bookings.size(); i++) {
            BookingRoom booking = bookings.get(i);
            System.out.println((i + 1) + ". ID: " + booking.getId()
                    + " | Nhận: " + booking.getCheckInDate()
                    + " | Trả: " + booking.getCheckOutDate());
        }

        System.out.print("Chọn phòng cần đánh giá (số thứ tự): ");
        int choice = getIntInput() - 1;
        if (choice < 0 || choice >= bookings.size()) {
            System.out.println("Lựa chọn không hợp lệ!");
            return;
        }

        BookingRoom booking = bookings.get(choice);
        if (!hasPaidInvoiceForBooking(invoiceDAO, loggedUser.getId(), booking.getId())) {
            System.out.println("Bạn cần thanh toán hóa đơn của đặt phòng này trước khi đánh giá.");
            return;
        }

        System.out.print("Đánh giá (1-5): ");
        int rating = getIntInput();
        if (rating < 1 || rating > 5) {
            System.out.println("Đánh giá phải từ 1 đến 5!");
            return;
        }

        System.out.print("Nhận xét (tối đa 500 ký tự): ");
        String comment = sc.nextLine();
        if (comment.length() > 500) {
            System.out.println("Nhận xét quá dài!");
            return;
        }

        boolean ok = reviewDAO.addReview(loggedUser.getId(), booking.getId(), rating, comment);
        System.out.println(ok ? "Thêm đánh giá thành công!" : "Thêm đánh giá thất bại.");
    }

    private static void viewMyReviews(ReviewDAO reviewDAO) {
        List<Review> reviews = reviewDAO.getReviewsByUserId(loggedUser.getId());
        if (reviews.isEmpty()) {
            System.out.println("Bạn chưa có đánh giá nào.");
            return;
        }

        System.out.println("\n==================================================================================================");
        System.out.printf("%-5s %-10s %-10s %-20s %-30s%n", "STT", "ID", "Đánh giá", "Ngày đánh giá", "Nhận xét");
        System.out.println("==================================================================================================");

        for (int i = 0; i < reviews.size(); i++) {
            Review r = reviews.get(i);
            String ratingText = getRatingText(r.getRating());
            String preview = r.getComment().length() > 30 ? r.getComment().substring(0, 30) + "..." : r.getComment();
            System.out.printf("%-5d %-10d %-10s %-20s %-30s%n",
                    i + 1, r.getId(), ratingText, r.getCreatedAt(), preview);
        }
        System.out.println("==================================================================================================");

        System.out.print("Xem chi tiết đánh giá? Chọn STT (0 để quay lại): ");
        int choice = getIntInput() - 1;
        if (choice >= 0 && choice < reviews.size()) {
            showReviewDetail(reviews.get(choice));
        }
    }

    private static void showReviewDetail(Review review) {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║            CHI TIẾT ĐÁNH GIÁ            ║");
        System.out.println("╠════════════════════════════════════════╣");
        System.out.printf("║ ID:           %-28d ║%n", review.getId());
        System.out.printf("║ Đánh giá:     %-28s ║%n", getRatingText(review.getRating()));
        System.out.printf("║ Ngày đánh giá:%-28s ║%n", review.getCreatedAt());
        System.out.println("║ Nhận xét:                              ║");
        String[] lines = review.getComment().split("(?<=\\G.{38})");
        for (String line : lines) {
            System.out.printf("║   %-36s ║%n", line);
        }
        System.out.println("╚════════════════════════════════════════╝");
    }

    private static void updateReview(ReviewDAO reviewDAO) {
        List<Review> reviews = reviewDAO.getReviewsByUserId(loggedUser.getId());
        if (reviews.isEmpty()) {
            System.out.println("Bạn chưa có đánh giá nào.");
            return;
        }

        System.out.print("Nhập ID đánh giá cần sửa: ");
        int reviewId = getIntInput();
        Review review = reviewDAO.getReviewById(reviewId);

        if (review == null || review.getUserId() != loggedUser.getId()) {
            System.out.println("Không tìm thấy đánh giá hoặc bạn không có quyền sửa.");
            return;
        }

        System.out.print("Đánh giá mới (1-5): ");
        int rating = getIntInput();
        if (rating < 1 || rating > 5) {
            System.out.println("Đánh giá phải từ 1 đến 5!");
            return;
        }

        System.out.print("Nhận xét mới (tối đa 500 ký tự): ");
        String comment = sc.nextLine();
        if (comment.length() > 500) {
            System.out.println("Nhận xét quá dài!");
            return;
        }

        boolean ok = reviewDAO.updateReview(reviewId, rating, comment);
        System.out.println(ok ? "Cập nhật đánh giá thành công!" : "Cập nhật thất bại.");
    }

    private static void deleteReview(ReviewDAO reviewDAO) {
        System.out.print("Nhập ID đánh giá cần xóa: ");
        int reviewId = getIntInput();
        Review review = reviewDAO.getReviewById(reviewId);

        if (review == null || review.getUserId() != loggedUser.getId()) {
            System.out.println("Không tìm thấy đánh giá hoặc bạn không có quyền xóa.");
            return;
        }

        System.out.print("Bạn có chắc muốn xóa? (y/n): ");
        String confirm = sc.nextLine();
        if (confirm.equalsIgnoreCase("y")) {
            boolean ok = reviewDAO.deleteReview(reviewId);
            System.out.println(ok ? "Xóa đánh giá thành công!" : "Xóa thất bại.");
        } else {
            System.out.println("Hủy xóa.");
        }
    }

    private static void viewAllReviewsAdmin() {
        ReviewDAO reviewDAO = new ReviewDAO();
        UserDAO userDAO = new UserDAO();
        CustomerDAO customerDAO = new CustomerDAO();
        List<Review> reviews = reviewDAO.getAllReviews();

        if (reviews.isEmpty()) {
            System.out.println("Chưa có đánh giá nào.");
            return;
        }

        System.out.println("\n════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════");
        System.out.printf("%-8s %-22s %-15s %-18s %-12s %-40s%n",
                "ID", "Tên khách hàng", "Email", "Địa chỉ", "Đánh giá", "Nhận xét");
        System.out.println("════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════");

        for (Review review : reviews) {
            User user = userDAO.getUserById(review.getUserId());
            Customer customer = customerDAO.getCustomerByUserId(review.getUserId());
            String customerName = user != null ? user.getFullName() : "N/A";
            String email = user != null ? user.getEmail() : "N/A";
            String address = customer != null ? customer.getAddress() : "N/A";
            String ratingText = getRatingText(review.getRating());
            String comment = review.getComment();
            if (comment.length() > 37) {
                comment = comment.substring(0, 37) + "...";
            }

            System.out.printf("%-8d %-22s %-15s %-18s %-12s %-40s%n",
                    review.getId(), customerName, email, address, ratingText, comment);
        }
        System.out.println("════════════════════════════════════════════════════════════════════════════════════════════════════════════════════════");
    }

    private static void viewRevenueStatistics() {
        InvoiceDAO invoiceDAO = new InvoiceDAO();
        List<Invoice> invoices = invoiceDAO.getAllInvoices();
        if (invoices.isEmpty()) {
            System.out.println("Chưa có hóa đơn để thống kê doanh thu.");
            return;
        }

        double totalPaidRevenue = 0;
        double todayRevenue = 0;
        double currentMonthRevenue = 0;
        int paidCount = 0;
        int pendingCount = 0;
        LocalDate today = LocalDate.now();
        Map<String, Double> monthlyRevenue = new TreeMap<>();

        for (Invoice invoice : invoices) {
            if (!"paid".equalsIgnoreCase(invoice.getStatus())) {
                pendingCount++;
                continue;
            }

            paidCount++;
            totalPaidRevenue += invoice.getTotalPrice();

            String createdAt = invoice.getCreatedAt();
            if (createdAt == null || createdAt.length() < 10) {
                continue;
            }

            LocalDate invoiceDate;
            try {
                invoiceDate = LocalDate.parse(createdAt.substring(0, 10));
            } catch (DateTimeParseException e) {
                continue;
            }

            if (invoiceDate.equals(today)) {
                todayRevenue += invoice.getTotalPrice();
            }
            if (invoiceDate.getYear() == today.getYear() && invoiceDate.getMonthValue() == today.getMonthValue()) {
                currentMonthRevenue += invoice.getTotalPrice();
            }

            String monthKey = String.format("%d-%02d", invoiceDate.getYear(), invoiceDate.getMonthValue());
            monthlyRevenue.put(monthKey, monthlyRevenue.getOrDefault(monthKey, 0.0) + invoice.getTotalPrice());
        }

        System.out.println("\n===== THỐNG KÊ DOANH THU =====");
        System.out.printf("Tổng hóa đơn paid   : %d%n", paidCount);
        System.out.printf("Tổng hóa đơn pending: %d%n", pendingCount);
        System.out.printf("Doanh thu hôm nay   : %.2f VNĐ%n", todayRevenue);
        System.out.printf("Doanh thu tháng này : %.2f VNĐ%n", currentMonthRevenue);
        System.out.printf("Tổng doanh thu paid : %.2f VNĐ%n", totalPaidRevenue);

        System.out.println("\n--- Doanh thu theo tháng (paid) ---");
        if (monthlyRevenue.isEmpty()) {
            System.out.println("Chưa có dữ liệu doanh thu paid theo tháng.");
            return;
        }

        System.out.println("========================================");
        System.out.printf("%-12s %-20s%n", "Tháng", "Doanh thu (VNĐ)");
        System.out.println("----------------------------------------");
        for (Map.Entry<String, Double> entry : monthlyRevenue.entrySet()) {
            System.out.printf("%-12s %-20.2f%n", entry.getKey(), entry.getValue());
        }
        System.out.println("========================================");
    }

    private static String getRatingText(int rating) {
        switch (rating) {
            case 1: return "Rất tệ";
            case 2: return "Tệ";
            case 3: return "Bình thường";
            case 4: return "Tốt";
            case 5: return "Tuyệt vời";
            default: return "Không xác định";
        }
    }


    // Qly hóa đơn khách phía admin
    private static void manageInvoices() {
        InvoiceDAO invoiceDAO = new InvoiceDAO();
        RoomTypeDAO roomTypeDAO = new RoomTypeDAO();
        BookingRoomDAO bookingRoomDAO = new BookingRoomDAO();
        BookingServiceDAO bookingServiceDAO = new BookingServiceDAO();
        while (true) {
            System.out.println("╔═════════════════════════════════════╗");
            System.out.println("║           QUẢN LÝ HÓA ĐƠN           ║");
            System.out.println("╠═════════════════════════════════════╣");
            System.out.println("║        1. Tạo hóa đơn               ║");
            System.out.println("║        2. Xem tất cả hóa đơn        ║");
            System.out.println("║        3. Cập nhật trạng thái       ║");
            System.out.println("║        4. Xem chi tiết hóa đơn      ║");
            System.out.println("║        5. Xóa hóa đơn               ║");
            System.out.println("║        0. Quay lại                  ║");
            System.out.println("╚═════════════════════════════════════╝");
            System.out.print("=> Chọn: ");
            int choice = getIntInput();
            switch (choice) {
                case 1: createInvoice(roomTypeDAO, bookingRoomDAO, bookingServiceDAO, invoiceDAO); break;
                case 2: viewAllInvoices(invoiceDAO); break;
                case 3: updateInvoiceStatus(invoiceDAO); break;
                case 4: showInvoiceDetail(invoiceDAO, bookingRoomDAO, roomTypeDAO, bookingServiceDAO); break;
                case 5: deleteInvoice(invoiceDAO); break;
                case 0: return;
                default: System.out.println("Lựa chọn không hợp lệ!");
            }
        }
    }

    private static void createInvoice(RoomTypeDAO roomTypeDAO, BookingRoomDAO bookingRoomDAO,
                                      BookingServiceDAO bookingServiceDAO, InvoiceDAO invoiceDAO) {
        System.out.print("Nhập ID khách hàng: ");
        int userId = getIntInput();
        System.out.print("Nhập ID đặt phòng: ");
        int bookingRoomId = getIntInput();

        BookingRoom booking = bookingRoomDAO.getBookingsByUserId(userId).stream()
                .filter(b -> b.getId() == bookingRoomId).findFirst().orElse(null);
        if (booking == null) {
            System.out.println("Không tìm thấy đặt phòng!");
            return;
        }

        RoomType roomType = roomTypeDAO.getRoomTypeById(booking.getRoomtypeId());
        if (roomType == null) {
            System.out.println("Không tìm thấy loại phòng!");
            return;
        }

        long days = ChronoUnit.DAYS.between(LocalDate.parse(booking.getCheckInDate()),
                LocalDate.parse(booking.getCheckOutDate()));
        double totalRoomPrice = roomType.getPricePerDay() * days;

        List<BookingService> services = bookingServiceDAO.getBookedServicesByUserId(userId);
        double totalServicePrice = 0;
        for (BookingService bs : services) {
            totalServicePrice += bs.getGia() * bs.getQuantity();
        }

        double totalPrice = totalRoomPrice + totalServicePrice;
        boolean ok = invoiceDAO.createInvoice(userId, bookingRoomId, totalRoomPrice, totalServicePrice, totalPrice, "pending");
        System.out.println(ok ? "Tạo hóa đơn thành công!" : "Tạo hóa đơn thất bại.");
    }

    private static void viewAllInvoices(InvoiceDAO invoiceDAO) {
        List<Invoice> invoices = invoiceDAO.getAllInvoices();
        if (invoices.isEmpty()) {
            System.out.println("Danh sách hóa đơn trống!");
            return;
        }
        UserDAO userDAO = new UserDAO();
        System.out.println("\n══════════════════════════════════════════════════════════════════════════════════════════════════════");
        System.out.printf("%-4s %-8s %-24s %-10s %-16s %-10s %-19s%n",
                "ID", "UserID", "Khách hàng", "BookingID", "Tổng tiền", "Trạng thái", "Ngày tạo");
        System.out.println("──────────────────────────────────────────────────────────────────────────────────────────────────────");
        for (Invoice inv : invoices) {
            User user = userDAO.getUserById(inv.getUserId());
            String customerName = user != null ? user.getFullName() : "N/A";
            System.out.printf("%-4d %-8d %-24s %-10d %-16.2f %-10s %-19s%n",
                    inv.getId(), inv.getUserId(), customerName, inv.getBookingRoomId(), inv.getTotalPrice(),
                    inv.getStatus(), inv.getCreatedAt());
        }
        System.out.println("═══════════════════════════════════════════════════════════════════════════════════════════════════");
        }

    private static void updateInvoiceStatus(InvoiceDAO invoiceDAO) {
        System.out.print("Nhập ID hóa đơn: ");
        int invoiceId = getIntInput();
        Invoice invoice = invoiceDAO.getInvoiceById(invoiceId);
        if (invoice == null) {
            System.out.println("Không tìm thấy hóa đơn!");
            return;
        }
        System.out.println("Trạng thái hiện tại: " + invoice.getStatus());
        System.out.print("Trạng thái mới (pending/paid): ");
        String newStatus = sc.nextLine();
        boolean ok = invoiceDAO.updateInvoiceStatus(invoiceId, newStatus);
        System.out.println(ok ? "Cập nhật thành công!" : "Cập nhật thất bại.");
    }

    private static void showInvoiceDetail(InvoiceDAO invoiceDAO, BookingRoomDAO bookingRoomDAO,
                                          RoomTypeDAO roomTypeDAO, BookingServiceDAO bookingServiceDAO) {
        System.out.print("Nhập ID hóa đơn: ");
        int invoiceId = getIntInput();
        Invoice invoice = invoiceDAO.getInvoiceById(invoiceId);
        if (invoice == null) {
            System.out.println("Không tìm thấy hóa đơn!");
            return;
        }

        BookingRoom booking = bookingRoomDAO.getBookingsByUserId(invoice.getUserId()).stream()
                .filter(b -> b.getId() == invoice.getBookingRoomId()).findFirst().orElse(null);
        if (booking == null) {
            System.out.println("Không tìm thấy thông tin đặt phòng cho hóa đơn này.");
            return;
        }

        RoomType roomType = roomTypeDAO.getRoomTypeById(booking.getRoomtypeId());
        if (roomType == null) {
            System.out.println("Không tìm thấy loại phòng cho hóa đơn này.");
            return;
        }

        User user = new UserDAO().getUserById(invoice.getUserId());
        String customerName = user != null ? user.getFullName() : "N/A";

        List<BookingService> services = bookingServiceDAO.getBookedServicesByUserId(invoice.getUserId());

        printInvoiceBoxTop();
        printInvoiceBoxLine(centerText("CHI TIẾT HÓA ĐƠN #" + invoiceId, INVOICE_BOX_WIDTH));
        printInvoiceBoxDivider();
        printInvoiceBoxLine("Trạng thái: " + invoice.getStatus());
        printInvoiceBoxLine("Khách hàng: " + customerName);
        printInvoiceBoxDivider();
        printInvoiceBoxLine(centerText("THÔNG TIN PHÒNG", INVOICE_BOX_WIDTH));
        long days = ChronoUnit.DAYS.between(LocalDate.parse(booking.getCheckInDate()),
                LocalDate.parse(booking.getCheckOutDate()));
        printInvoiceBoxLine("Loại phòng: " + roomType.getName());
        printInvoiceBoxLine("Ngày nhận: " + booking.getCheckInDate() + " | Ngày trả: " + booking.getCheckOutDate());
        printInvoiceBoxLine(String.format("Giá/ngày: %.0f VNĐ | Số ngày: %d", roomType.getPricePerDay(), days));
        printInvoiceBoxLine(String.format("Thành tiền: %.0f VNĐ", invoice.getTotalRoomPrice()));
        printInvoiceBoxDivider();
        printInvoiceBoxLine(centerText("DANH SÁCH DỊCH VỤ", INVOICE_BOX_WIDTH));
        for (BookingService bs : services) {
            String serviceLine = String.format("• %s %d×%.0f = %.0f VNĐ",
                bs.getServiceName(), bs.getQuantity(), bs.getGia(), bs.getGia() * bs.getQuantity());
            printInvoiceBoxLine(serviceLine);
        }
        printInvoiceBoxLine(String.format("Tổng dịch vụ: %.0f VNĐ", invoice.getTotalServicePrice()));
        printInvoiceBoxDivider();
        printInvoiceBoxLine(String.format("TỔNG CỘNG: %.0f VNĐ", invoice.getTotalPrice()));
        printInvoiceBoxLine("Ngày tạo: " + invoice.getCreatedAt());
        printInvoiceBoxBottom();
    }

    private static void deleteInvoice(InvoiceDAO invoiceDAO) {
        System.out.print("Nhập ID hóa đơn cần xóa: ");
        int invoiceId = getIntInput();
        System.out.print("Bạn có chắc chắn xóa? (y/n): ");
        String confirm = sc.nextLine();
        if (confirm.equalsIgnoreCase("y")) {
            boolean ok = invoiceDAO.deleteInvoice(invoiceId);
            System.out.println(ok ? "Xóa hóa đơn thành công!" : "Xóa hóa đơn thất bại.");
        } else {
            System.out.println("Hủy xóa.");
        }
    }
 
    // Menu hóa đơn phía khách
    private static void manageCustomerInvoices() {
        InvoiceDAO invoiceDAO = new InvoiceDAO();
        BookingRoomDAO bookingRoomDAO = new BookingRoomDAO();
        RoomTypeDAO roomTypeDAO = new RoomTypeDAO();
        BookingServiceDAO bookingServiceDAO = new BookingServiceDAO();
        while (true) {
            System.out.println("╔═════════════════════════════════════════════════╗");
            System.out.println("║                HÓA ĐƠN CỦA BẠN                  ║");
            System.out.println("╠═════════════════════════════════════════════════╣");
            System.out.println("║  1. Xem danh sách hóa đơn                       ║");
            System.out.println("║  2. Xem chi tiết hóa đơn                        ║");
            System.out.println("║  3. Thanh toán hóa đơn (pending -> paid)        ║");
            System.out.println("║  0. Quay lại                                    ║");
            System.out.println("╚═════════════════════════════════════════════════╝");
           
            System.out.print("=> Chọn: ");
            int choice = getIntInput();
            switch (choice) {
                case 1: viewMyInvoices(invoiceDAO); break;
                case 2: viewMyInvoiceDetail(invoiceDAO, bookingRoomDAO, roomTypeDAO, bookingServiceDAO); break;
                case 3: confirmMyInvoicePayment(invoiceDAO); break;
                case 0: return;
                default: System.out.println("Lựa chọn không hợp lệ!");
            }
        }
    }

    private static void viewMyInvoices(InvoiceDAO invoiceDAO) {
        List<Invoice> invoices = invoiceDAO.getInvoicesByUserId(loggedUser.getId());
        if (invoices.isEmpty()) {
            System.out.println("Bạn chưa có hóa đơn nào.");
            return;
        }
        System.out.println("\n════════════════════════════════════════════════════════════════════════════════");
        System.out.printf("%-5s %-12s %-18s %-20s %-15s%n", "ID", "BookingID", "Tổng tiền", "Trạng thái", "Ngày tạo");
        System.out.println("────────────────────────────────────────────────────────────────────────────────");
        for (Invoice inv : invoices) {
            System.out.printf("%-5d %-12d %-18.2f %-20s %-15s%n",
                    inv.getId(), inv.getBookingRoomId(), inv.getTotalPrice(), inv.getStatus(), inv.getCreatedAt());
        }
        System.out.println("════════════════════════════════════════════════════════════════════════════════");
    }

    private static void viewMyInvoiceDetail(InvoiceDAO invoiceDAO, BookingRoomDAO bookingRoomDAO,
                                            RoomTypeDAO roomTypeDAO, BookingServiceDAO bookingServiceDAO) {
        System.out.print("Nhập ID hóa đơn: ");
        int invoiceId = getIntInput();
        Invoice invoice = invoiceDAO.getInvoiceById(invoiceId);
        if (invoice == null) {
            System.out.println("Không tìm thấy hóa đơn!");
            return;
        }
        if (invoice.getUserId() != loggedUser.getId()) {
            System.out.println("Bạn không có quyền xem hóa đơn này.");
            return;
        }

        BookingRoom booking = bookingRoomDAO.getBookingsByUserId(loggedUser.getId()).stream()
                .filter(b -> b.getId() == invoice.getBookingRoomId()).findFirst().orElse(null);
        if (booking == null) {
            System.out.println("Không tìm thấy thông tin đặt phòng cho hóa đơn này.");
            return;
        }

        RoomType roomType = roomTypeDAO.getRoomTypeById(booking.getRoomtypeId());
        if (roomType == null) {
            System.out.println("Không tìm thấy loại phòng cho hóa đơn này.");
            return;
        }

        List<BookingService> services = bookingServiceDAO.getBookedServicesByUserId(loggedUser.getId());

        printInvoiceBoxTop();
        printInvoiceBoxLine(centerText("CHI TIẾT HÓA ĐƠN #" + invoiceId, INVOICE_BOX_WIDTH));
        printInvoiceBoxDivider();
        printInvoiceBoxLine("Trạng thái: " + invoice.getStatus());
        printInvoiceBoxLine("Khách hàng: " + loggedUser.getFullName());
        printInvoiceBoxDivider();
        printInvoiceBoxLine(centerText("THÔNG TIN PHÒNG", INVOICE_BOX_WIDTH));
        long days = ChronoUnit.DAYS.between(LocalDate.parse(booking.getCheckInDate()),
                LocalDate.parse(booking.getCheckOutDate()));
        printInvoiceBoxLine("Loại phòng: " + roomType.getName());
        printInvoiceBoxLine("Ngày nhận: " + booking.getCheckInDate() + " | Ngày trả: " + booking.getCheckOutDate());
        printInvoiceBoxLine(String.format("Giá/ngày: %.0f VNĐ | Số ngày: %d", roomType.getPricePerDay(), days));
        printInvoiceBoxLine(String.format("Thành tiền: %.0f VNĐ", invoice.getTotalRoomPrice()));
        printInvoiceBoxDivider();
        printInvoiceBoxLine(centerText("DANH SÁCH DỊCH VỤ", INVOICE_BOX_WIDTH));
        for (BookingService bs : services) {
            String serviceLine = String.format("• %s %d×%.0f = %.0f VNĐ",
                bs.getServiceName(), bs.getQuantity(), bs.getGia(), bs.getGia() * bs.getQuantity());
            printInvoiceBoxLine(serviceLine);
        }
        printInvoiceBoxLine(String.format("Tổng dịch vụ: %.0f VNĐ", invoice.getTotalServicePrice()));
        printInvoiceBoxDivider();
        printInvoiceBoxLine(String.format("TỔNG CỘNG: %.0f VNĐ", invoice.getTotalPrice()));
        printInvoiceBoxLine("Ngày tạo: " + invoice.getCreatedAt());
        printInvoiceBoxBottom();
    }

    private static void confirmMyInvoicePayment(InvoiceDAO invoiceDAO) {
        System.out.print("Nhập ID hóa đơn cần xác nhận thanh toán: ");
        int invoiceId = getIntInput();
        Invoice invoice = invoiceDAO.getInvoiceById(invoiceId);
        if (invoice == null) {
            System.out.println("Không tìm thấy hóa đơn!");
            return;
        }
        if (invoice.getUserId() != loggedUser.getId()) {
            System.out.println("Bạn không có quyền xác nhận hóa đơn này.");
            return;
        }
        if (!"pending".equalsIgnoreCase(invoice.getStatus())) {
            System.out.println("Hóa đơn này không ở trạng thái pending.");
            return;
        }

        System.out.print("Xác nhận đã thanh toán hóa đơn này? (y/n): ");
        String confirm = sc.nextLine();
        if (!confirm.equalsIgnoreCase("y")) {
            System.out.println("Đã hủy xác nhận thanh toán.");
            return;
        }

        boolean ok = invoiceDAO.updateInvoiceStatus(invoiceId, "paid");
        System.out.println(ok ? "Xác nhận thanh toán thành công!" : "Xác nhận thanh toán thất bại.");
    }

    private static boolean hasAnyPaidInvoice(int userId) {
        InvoiceDAO invoiceDAO = new InvoiceDAO();
        List<Invoice> invoices = invoiceDAO.getInvoicesByUserId(userId);
        for (Invoice invoice : invoices) {
            if ("paid".equalsIgnoreCase(invoice.getStatus())) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasPaidInvoiceForBooking(InvoiceDAO invoiceDAO, int userId, int bookingRoomId) {
        List<Invoice> invoices = invoiceDAO.getInvoicesByUserId(userId);
        for (Invoice invoice : invoices) {
            if (invoice.getBookingRoomId() == bookingRoomId && "paid".equalsIgnoreCase(invoice.getStatus())) {
                return true;
            }
        }
        return false;
    }

    private static final int INVOICE_BOX_WIDTH = 62;

    private static void printInvoiceBoxTop() {
        System.out.println("\n╔" + "═".repeat(INVOICE_BOX_WIDTH) + "╗");
    }

    private static void printInvoiceBoxDivider() {
        System.out.println("╠" + "═".repeat(INVOICE_BOX_WIDTH) + "╣");
    }

    private static void printInvoiceBoxBottom() {
        System.out.println("╚" + "═".repeat(INVOICE_BOX_WIDTH) + "╝");
    }

    private static void printInvoiceBoxLine(String text) {
        System.out.printf("║%-" + INVOICE_BOX_WIDTH + "s║%n", fitInvoiceText(text));
    }

    private static String centerText(String text, int width) {
        String safe = fitInvoiceText(text);
        int padding = Math.max(0, width - safe.length());
        int left = padding / 2;
        int right = padding - left;
        return " ".repeat(left) + safe + " ".repeat(right);
    }

    private static String fitInvoiceText(String text) {
        if (text == null) return "";
        if (text.length() <= INVOICE_BOX_WIDTH) return text;
        return text.substring(0, INVOICE_BOX_WIDTH - 3) + "...";
    }

    private static int getIntInput() {
        while (true) {
            try {
                return Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Vui lòng nhập số hợp lệ: ");
            }
        }
    }

    private static LocalDate readDateInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println("Ngày không hợp lệ. Vui lòng nhập đúng định dạng YYYY-MM-DD.");
            }
        }
    }

    private static String normalizeServiceLevel(String rawLevel) {
        if (rawLevel == null) return "Standard";
        String normalized = rawLevel.trim().toLowerCase();
        switch (normalized) {
            case "gold":
                return "Gold";
            case "platinum":
                return "Platinum";
            case "standard":
            case "":
            default:
                return "Standard";
        }
    }

    // Helper method để chuyển đổi level string thành numeric tier
    private static int getMembershipTier(String level) {
        if (level == null) return 1;
        String normalized = level.trim().toLowerCase();
        switch (normalized) {
            case "platinum":
                return 3;
            case "gold":
                return 2;
            case "standard":
            default:
                return 1;
        }
    }

    // Kiểm tra xem khách hàng có thể sử dụng dịch vụ này không
    private static boolean canAccessServiceLevel(String serviceLevel, String customerLevel) {
        int serviceTier = getMembershipTier(serviceLevel);
        int customerTier = getMembershipTier(customerLevel);
        return customerTier >= serviceTier;
    }
}