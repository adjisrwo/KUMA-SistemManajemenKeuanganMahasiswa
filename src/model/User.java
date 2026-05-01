package model;

public class User {
    private int    id;
    private String nama;
    private String email;
    private String password;
    private String photoPath; // NEW: path foto profil

    public User() {}

    public User(int id, String nama, String email, String password) {
        this(id, nama, email, password, null);
    }

    public User(int id, String nama, String email, String password, String photoPath) {
        this.id        = id;
        this.nama      = nama;
        this.email     = email;
        this.password  = password;
        this.photoPath = photoPath;
    }

    public User(String nama, String email, String password) {
        this(0, nama, email, password, null);
    }

    // Getters
    public int    getId()        { return id; }
    public String getNama()      { return nama; }
    public String getEmail()     { return email; }
    public String getPassword()  { return password; }
    public String getPhotoPath() { return photoPath; }

    // Setters
    public void setId(int id)             { this.id = id; }
    public void setNama(String nama)      { this.nama = nama; }
    public void setEmail(String email)    { this.email = email; }
    public void setPassword(String pw)    { this.password = pw; }
    public void setPhotoPath(String path) { this.photoPath = path; }

    /** Apakah user punya foto custom */
    public boolean hasPhoto() {
        return photoPath != null && !photoPath.isBlank();
    }

    /** Inisial dari nama (untuk avatar default) */
    public String getInitial() {
        return nama != null && !nama.isBlank()
               ? String.valueOf(nama.charAt(0)).toUpperCase()
               : "?";
    }

    @Override
    public String toString() {
        return "User{id=" + id + ", nama='" + nama + "', email='" + email + "'}";
    }
}