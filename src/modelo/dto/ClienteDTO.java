package modelo.dto;

/**
 * ClienteDTO — transporta datos del cliente entre capas.
 * REGLA: solo atributos + getters/setters. NUNCA logica de negocio aqui.
 */
public class ClienteDTO {

    private int    id;
    private String nombre;
    private String apellido;
    private int    edad;
    private String telefono;
    private String tipo;        // "A", "B", "C" o null = sin tipo
    private String usuario;
    private String contrasena;
    private String rol;         // "admin" o "cliente"

    // ── GETTERS Y SETTERS ──────────────────────────────────────────────────────

    public int getId()                        { return id; }
    public void setId(int id)                 { this.id = id; }

    public String getNombre()                 { return nombre; }
    public void setNombre(String nombre)      { this.nombre = nombre; }

    public String getApellido()               { return apellido; }
    public void setApellido(String apellido)  { this.apellido = apellido; }

    public int getEdad()                      { return edad; }
    public void setEdad(int edad)             { this.edad = edad; }

    public String getTelefono()               { return telefono; }
    public void setTelefono(String telefono)  { this.telefono = telefono; }

    public String getTipo()                   { return tipo; }
    public void setTipo(String tipo)          { this.tipo = tipo; }

    public String getUsuario()                { return usuario; }
    public void setUsuario(String usuario)    { this.usuario = usuario; }

    public String getContrasena()             { return contrasena; }
    public void setContrasena(String c)       { this.contrasena = c; }

    public String getRol()                    { return rol; }
    public void setRol(String rol)            { this.rol = rol; }
}
