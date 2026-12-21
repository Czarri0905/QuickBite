# QuickBite
QuickBite is a self-service restaurant ordering kiosk application designed to make ordering fast, simple, and convenient. Customers can easily browse the menu, customize their meals with add-ons, review their order with automatic total calculation, and complete their payment smoothly.

Developed by: Prince Eco F. Barlisan, Alexis John C. Parba, and Cedji B. Teoxon


## Local Database Setup (MySQL)

1. **Start your local MySQL server**
   - **Standalone MySQL:** Open Windows Services (`services.msc`) and ensure `MySQL81` is **Running**.
   - **XAMPP / Laragon:** Open the control panel and click **Start** next to MySQL.
2. **Import the database**
   - Open your MySQL client (e.g., SQLyog or MySQL Workbench) and connect to `localhost` on port `3306`.
   - Create a database named `quickbite` (if not created automatically by the script) and execute `QuickBite Database.sql`.
3. **Configure your local credentials**
   - In the root `QuickBite` folder, duplicate `db.properties.example` and rename the copy to `db.properties`.
   - Importing `QuickBite Database.sql` creates a dedicated least-privilege MySQL user (`quickbite_app` / `quickbite123`) scoped only to the `quickbite` database, so everyone on the team can connect without using `root`.
   - Change the password in both MySQL and `db.properties` for any non-local deployment.