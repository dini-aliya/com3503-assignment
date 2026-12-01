import gmaths.*;
import java.util.ArrayList;
import java.util.List;
import com.jogamp.opengl.*;
import com.jogamp.opengl.util.texture.*;

public class Room {
    // walls
    public static final float WALL_WIDTH = 7f;
    public static final float DEPTH = 14f;
    public static final float HEIGHT = 7f;
    public static final float THICK = 0.5f;
    public static final float TOTAL_WIDTH = 3 * WALL_WIDTH;

    // window 6x6
    public static final float WIN_LENGTH = 6f;


    private List<Model> sections = new ArrayList<Model>();
    private Shader shader;
    private Light light;
    private Camera camera;
    private TextureLibrary textures;
    private GL3 gl;
    public Room(GL3 gl, Light light, Camera camera, TextureLibrary textures) {
        this.gl = gl;
        this.light = light;
        this.camera = camera;
        this.textures = textures;
        shader = new Shader(gl, "assets/shaders/vs_standard.txt",
                                "assets/shaders/fs_standard_ds.txt");

   
        buildFloor();
        buildSideWalls();
        buildBackWall();

    }

    public void render(GL3 gl) {
        for (Model s : sections) {
            s.render(gl);
        }
        
    }

    // Floors
    private void buildFloor() {
        addFloor("floor_area1", -WALL_WIDTH, 0f, 0f, WALL_WIDTH, 1f, DEPTH, textures.get("wooden_board"),null);
        addFloor("floor_area2", 0f, 0f, 0f, WALL_WIDTH, 1f, DEPTH, textures.get("sea"),null);
        addFloor("floor_area3", WALL_WIDTH, 0f, 0f, WALL_WIDTH, 1f, DEPTH, textures.get("marble"),null);
        
    }
    
    // Left and right walls
    private void buildSideWalls() {
        float x = TOTAL_WIDTH * 0.5f + THICK *0.5f;
        float len = DEPTH + THICK;
        float z = -THICK * 0.5f;
        float y = HEIGHT * 0.5f;
        addCube("wall_left",  -x, y, z, THICK, HEIGHT, len, textures.get("blue"),null);
        addCube("wall_right",  x, y, z, THICK, HEIGHT, len, textures.get("blue"),null);
    }

    // // ------------------------------------------------------------
    // // Back wall (z = -DEPTH/2 - THICK/2)
    // // ------------------------------------------------------------
    private void buildBackWall() {
        float z = -DEPTH *0.5f-THICK*0.5f;
        float y = HEIGHT * 0.5f ;
        float outerX = WALL_WIDTH ;

        
        addCube("wall_back_1",  -outerX, y, z, WALL_WIDTH, HEIGHT, THICK, textures.get("blue"),null);
        addCube("wall_back_3",  outerX, y, z, WALL_WIDTH, HEIGHT, THICK, textures.get("blue"),null);
        addCube("left_win", -WIN_LENGTH*0.5f, y, z, WALL_WIDTH-WIN_LENGTH, HEIGHT, THICK, textures.get("sea"),null);
        addCube("right_win", WIN_LENGTH*0.5f, y, z, WALL_WIDTH-WIN_LENGTH, HEIGHT, THICK, textures.get("sea"),null);
        addCube("top_win", 0, y+WIN_LENGTH*0.5f, z, WIN_LENGTH, HEIGHT-WIN_LENGTH, THICK, textures.get("sea"),null);
        addCube("bottom_win", 0, y-WIN_LENGTH*0.5f, z, WIN_LENGTH, HEIGHT-WIN_LENGTH, THICK, textures.get("sea"),null);
      
    }


    private void addFloor(String name,  float tx, float ty, float tz,
                            float sx, float sy, float sz, Texture diffuse, Texture specular) {

        Mesh mesh = new Mesh(gl, TwoTriangles.vertices.clone(), TwoTriangles.indices.clone());
        Mat4 modelMatrix = Mat4.multiply(Mat4Transform.translate(tx, ty, tz),
                                         Mat4Transform.scale(sx, sy, sz));
        Material material = new Material(new Vec3(0.1f, 0.5f, 0.91f), new Vec3(0.1f, 0.5f, 0.91f), new Vec3(0.3f, 0.3f, 0.3f), 4.0f);
        material.setDiffuseMap(diffuse);
        material.setSpecularMap(specular);
        material.setEmissionMap(null);
        
        sections.add(new Model(name, mesh, modelMatrix, shader, material, new Renderer(), light, camera));
    }
    private void addCube(String name,  float tx, float ty, float tz,
                            float sx, float sy, float sz, Texture diffuse, Texture specular) {
        
        Mesh mesh = new Mesh(gl, Cube.vertices.clone(), Cube.indices.clone());
        Mat4 modelMatrix = Mat4.multiply(Mat4Transform.translate(tx,ty,tz), 
                                         Mat4Transform.scale(sx,sy,sz));
  
        Material material = new Material();
        material.setDiffuseMap(diffuse);
        material.setSpecularMap(specular);
            
        material.setEmissionMap(null);
       
        sections.add(new Model(name, mesh, modelMatrix, shader, material,new Renderer(), light, camera));
       
    } 
}
