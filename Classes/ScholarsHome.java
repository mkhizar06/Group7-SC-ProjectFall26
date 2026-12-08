package Classes;

//  Scholarship Management System (G7)

//  ----------------------------------
//   |  M.Khizar (Team Lead)         |
//   |  Ahsan Ali                    |
//  ----------------------------------


public class ScholarsHome
{

    // User class
    public  class User
    {
       protected  int userID;
       protected  String name;
       protected  String email;
       protected  String password;
    }

    // Student fields are reserved for use by student workflows.
    @SuppressWarnings("unused")
    public  class Student
    {
       private String registrationNo;
       private String department;
       private int semester;
       private boolean isScholarshipHolder;
    }

    // Administrator fields are reserved for use by admin workflows.
    @SuppressWarnings("unused")
    public class Administrator
    {
        private int adminID;
        private String designation;

    }

    // Notification fields are reserved for use by notification workflows.
    @SuppressWarnings("unused")
    public class Notification
    {
        private int notificationID;
        private String message;
        private boolean isRead;

    }

    // Feedback fields are reserved for use by feedback workflows.
    @SuppressWarnings("unused")
    public class Feedback
    {
        private int feedbackID;
        private String comment;

    }

    // Advertisement fields are reserved for use by scholarship workflows.
    @SuppressWarnings("unused")
    public class ScholarshipAdvertisement
    {
        private int scholarshipID;
        private String title;
        private String category;
        private String description;
        private String applicationDeadline;
    }

    // Application fields are reserved for use by application workflows.
    @SuppressWarnings("unused")
    public class Application
    {
        private int applicationID;
        private String trackingID;
        private String status;
    }

    // Merit fields are reserved for use by eligibility and scoring workflows.
    @SuppressWarnings("unused")
    public class Merit
    {
        private String merit_basis;
        private double min_CGPA;
        private double max_FamIncome;
        private double merit_score;
        private double result;
    }

    // Biographical fields are reserved for use by applicant profile workflows.
    @SuppressWarnings("unused")
    public class BiographicalInfo
    {
        private String father_name;
        private String contact;
        private String address;
        private String cnic;
    }

    // Document fields are reserved for use by upload and review workflows.
    @SuppressWarnings("unused")
    public class Document
    {
        private int document_ID;
        private String file_name;
        private String file_type;
        private String upload_date;
        private String doc_type;
    }

}