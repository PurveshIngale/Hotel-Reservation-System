import java.sql.*;
import java.util.Scanner;

public class HotelReservationSystem {
    private static String url = "jdbc:mysql://localhost:3306/hoteldb";
    private static String username = "root";
    private static String password = "root@123";


    public static void main(String[] args) throws ClassNotFoundException, SQLException, InterruptedException {
        Connection con = null;
        Statement st = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println(e.getMessage());
        }

        try{
            con = DriverManager.getConnection(url, username, password);
            st = con.createStatement();
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }

        while(true){
            System.out.println();
            System.out.println("Hotel Management System");
            Scanner sc = new Scanner(System.in);
            System.out.println();
            System.out.println("1.Reserve a Room");
            System.out.println("2.View Reservations");
            System.out.println("3.Get Room Number");
            System.out.println("4.Update Reservations");
            System.out.println("5.Delete Reservations");
            System.out.println("6.Exit");
            int choice = sc.nextInt();

            switch(choice){
                case 1:
                    Reserveroom(con, st, sc);
                    break;

                case 2:
                    viewReservation(con, st);
                    break;
                case 3:
                    getroomnumber(st, con, sc);
                    break;
                case 4:
                    update(st, con, sc);
                    break;
                case 5:
                    deletereservations(st, con,sc);
                    break;
                case 6:
                    exit();
                    sc.close();
                    return;
                default:
                    System.out.println("Invalid choice. Try aain");
            }
        }
    }
    private static void Reserveroom(Connection con, Statement st,Scanner sc) {
        System.out.println("Enter Name:");
        String name = sc.next();
        sc.nextLine();
        System.out.println("Enter Room number");
        int number = sc.nextInt();
        System.out.println("Enter contact number");
        String contact = sc.next();
        sc.nextLine();

        String query = "insert into reservations(guest_name, room_no, contact_details)" +
                "values('" + name + "' , " + number + " , '" + contact + "')";
        try {
            int rows = st.executeUpdate(query);
            if (rows > 0) {
                System.out.println("Reservation successful");
            } else {
                System.out.println("Reservation unsuccessful");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void viewReservation(Connection con,Statement st) throws SQLException {
        String query = "SELECT reservation_id, guest_name, room_no, contact_details, reservation_date from reservations;";
        try {
            ResultSet res = st.executeQuery(query);
            while (res.next()) {
                int id = res.getInt("reservation_id");
                String name = res.getString("guest_name");
                int room_no = res.getInt("room_no");
                String contact = res.getString("contact_details");
                String reservation_date = res.getString("reservation_date").toString();
                System.out.println();
                System.out.println("Reservation id: " + id);
                System.out.println("Name: " + name);
                System.out.println("Contact details: " + contact);
                System.out.println("Reservation date: " + reservation_date);
                System.out.println();
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void getroomnumber(Statement st,Connection con,Scanner sc) {
        System.out.println("Enter name:");
        String name = sc.next();
        sc.nextLine();
        System.out.println("Enter reservation id:");
        int id = sc.nextInt();

        String query = "SELECT room_no, reservation_id, guest_name FROM reservations" +
                " WHERE reservation_id=" + id +
                " AND guest_name='" + name + "'";

        try {
            ResultSet res = st.executeQuery(query);
            if (res.next()) {
                int room = res.getInt("room_no");
                String person_name = res.getString("guest_name");
                int reservation_id = res.getInt("reservation_id");
                System.out.println();
                System.out.println("Room number: " + room);
                System.out.println("Name: " + person_name);
                System.out.println("Reservation ID: " + reservation_id);
                System.out.println();
            } else {
                System.out.println("Reservation not found for the reservation id and name");
            }
        }catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void update(Statement st,Connection con,Scanner sc){
        try {
            System.out.println("Enter the reservation id:");
            int reservation_id = sc.nextInt();
            sc.nextLine();

            if (!reservationExists(con, reservation_id,st)) {
                System.out.println("Reservation not found for given id");
                return;
            }
            System.out.println("Enter name:");
            String newname = sc.next();
            System.out.println("Enter room number:");
            int newroom = sc.nextInt();
            System.out.println("Enter contact details:");
            String newcontact = sc.next();

            String query = "UPDATE reservations " +
                    "SET guest_name='" + newname + "', " +
                    "room_no=" + newroom + ", " +
                    "contact_details='" + newcontact + "' " +
                    "WHERE reservation_id=" + reservation_id;

            try{
            int value = st.executeUpdate(query);
            if (value > 0) {
                System.out.println("Reservation values updated");
            } else {
                System.out.println("Reservation updation failed");
            }
        }
        catch (SQLException e) {
                e.printStackTrace();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        }

        private static boolean reservationExists(Connection con, int reservation_id,Statement st){
        try{
            String query = "SELECT reservation_id FROM reservations WHERE reservation_id="+reservation_id;
            try
                    (ResultSet res = st.executeQuery(query)){
                    return res.next();
                }
            }catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private static void deletereservations(Statement st,Connection con,Scanner sc){
        try{
            System.out.println("Enter the reservation id to delete:");
            int reservation_id = sc.nextInt();
            sc.nextLine();

            if(!reservationExists(con,reservation_id,st)){
                System.out.println("Reservation not found for the given id");
                return;
            }

            String query = "DELETE FROM reservations WHERE reservation_id="+reservation_id;

            try{
                    int value = st.executeUpdate(query);
                    if(value>0){
                        System.out.println("Reservation deleted successfully");
                    }
                    else{
                        System.out.println("Deletion unsuccessful");
                    }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }catch(Exception e){
            e.printStackTrace();
        }
    }

    public static void exit() throws InterruptedException{
        System.out.println("Exiting system");
        int i=0;
        while(i!=0){
            System.out.println(".");
            Thread.sleep(450);
            i--;
        }
        System.out.println();
        System.out.println("Thank you for using Hotel");
    }
}
