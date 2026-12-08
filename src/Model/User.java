/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

/**
 *
 * @author camil
 */
public class User {
    private Integer id;
    private String Username;
    private Integer rol;

    public User(Integer id, Integer rol, String Username) {
        this.id = id;
        this.Username= Username;
        this.rol = rol;
    }

    public Integer getId() { 
        return id;
    }
    
    public Integer getRol() { 
        return rol;
    }
    
    public String getName(){
        return Username;
    }
}