package models;

/*
CHIA KOH SUAN
 Abstract parent class for all application types
 This file contains 3 classes:
    - Application       
    - ViewingRequest    
    - RentalApplication 
*/

//class 1/3 - Application (Abstract parent class)

public abstract class Application {
   private String applicationID;
   private Tenant tenant;         // the tenant who submitted this
   private Property property;     // the property being applied for
   private String applicationDate;
   private String status;         // Pending; Approved; Rejected; In progress...

   public Application(String applicationID, Tenant tenant, Property property, String applicationDate) {
      this.applicationID = applicationID;
      this.tenant = tenant;
      this.property = property;
      this.applicationDate = applicationDate;
      this.status = "Pending";   // default status when first submitted
   }

   // Getters & Setters
   public String getApplicationID() {
      return this.applicationID;
   }

   public void setApplicationID(String applicationID) {
      this.applicationID = applicationID;
   }

   public Tenant getTenant() {
      return this.tenant;
   }

   public void setTenant(Tenant tenant) {
      this.tenant = tenant;
   }

   public Property getProperty() {
      return this.property;
   }

   public void setProperty(Property property) {
      this.property = property;
   }
   
   // Helper method to get property ID
   public String getPropertyID() {
      return property != null ? property.getPropertyId() : null;
   }

   public String getApplicationDate() {
      return this.applicationDate;
   }

   public void setApplicationDate(String applicationDate) {
      this.applicationDate = applicationDate;
   }

   public String getStatus() {
      return this.status;
   }

   public void setStatus(String status) {
      this.status = status;
   }

   // Two abstract methods
   public abstract String getApplicationType();

   public abstract void displaySummary();
}


//class 2/3 - ViewingRequest (subclass)
class ViewingRequest extends Application {
    
    // attributes
    private String preferredDate;   // 希望看房的日期
    private String preferredTime;   // 希望看房的时间
    private String addNote;         // Additional notes from tenant

    public ViewingRequest(String applicationID, Tenant tenant, Property property, 
                          String applicationDate, String preferredDate, 
                          String preferredTime, String addNote) {
        super(applicationID, tenant, property, applicationDate);
        this.preferredDate = preferredDate;
        this.preferredTime = preferredTime;
        this.addNote = addNote;
    }

    // Getters and Setters
    public String getPreferredDate() {
        return preferredDate; 
    }
    
    public void setPreferredDate(String preferredDate) { 
        this.preferredDate = preferredDate; 
    }
 
    public String getPreferredTime() {
        return preferredTime; 
    }

    public void setPreferredTime(String preferredTime) { 
        this.preferredTime = preferredTime; 
    }
 
    public String getAddNote() { 
        return addNote; 
    }

    public void setAddNote(String addNote) { 
        this.addNote = addNote; 
    }

    @Override
    public String getApplicationType() {
        return "Request to View";
    }
 
    @Override
    public void displaySummary() {
        System.out.println("App ID      : " + getApplicationID());
        System.out.println("Type        : " + getApplicationType());
        System.out.println("Property ID : " + getPropertyID());
        System.out.println("Date        : " + getApplicationDate());
        System.out.println("View On     : " + preferredDate + " at " + preferredTime);
        System.out.println("Notes       : " + ((addNote == null || addNote.isEmpty()) ? "None" : addNote));
        System.out.println("Status      : " + getStatus());
    }
}


//class 3/3 - RentalApplication (subclass)
class RentalApplication extends Application {

    // RentalApplication-specific variables
    private String moveInDate;           // 希望搬入日期
    private int leaseDurationMonths;     // 租期（月）
    private String tenantMessage;        // 租客自我介绍
 
    public RentalApplication(String applicationID, Tenant tenant, Property property, 
                             String applicationDate, String moveInDate, 
                             int leaseDurationMonths, String tenantMessage) {
        super(applicationID, tenant, property, applicationDate); 
        this.moveInDate = moveInDate;
        this.leaseDurationMonths = leaseDurationMonths;
        this.tenantMessage = tenantMessage;
    }

    // Getters & Setters
    public String getMoveInDate() {
        return moveInDate;
    }
 
    public void setMoveInDate(String moveInDate) {
        this.moveInDate = moveInDate;
    }
 
    public int getLeaseDurationMonths() {
        return leaseDurationMonths;
    }
 
    public void setLeaseDurationMonths(int leaseDurationMonths) {
        this.leaseDurationMonths = leaseDurationMonths;
    }
 
    public String getTenantMessage() {
        return tenantMessage;
    }
 
    public void setTenantMessage(String tenantMessage) {
        this.tenantMessage = tenantMessage;
    }
 
    @Override
    public String getApplicationType() {
        return "Application to Rent";
    }
 
    @Override
    public void displaySummary() {
        System.out.println("App ID      : " + getApplicationID());
        System.out.println("Type        : " + getApplicationType());
        System.out.println("Property ID : " + getPropertyID());
        System.out.println("Date        : " + getApplicationDate());
        System.out.println("Move In     : " + moveInDate);
        System.out.println("Duration    : " + leaseDurationMonths + " month(s)");
        System.out.println("Message     : " + ((tenantMessage == null || tenantMessage.isEmpty()) ? "None" : tenantMessage));
        System.out.println("Status      : " + getStatus());
    }
}