import gmaths.*;

import java.nio.*;
import com.jogamp.common.nio.*;
import com.jogamp.opengl.*;
import com.jogamp.opengl.util.*;
import com.jogamp.opengl.util.awt.*;
import com.jogamp.opengl.util.glsl.*;

import com.jogamp.opengl.util.texture.*;
  
public class Robbie_GLEventListener implements GLEventListener {
  
  private static final boolean DISPLAY_SHADERS = false;
  private Camera camera;
    
  /* The constructor is not used to initialise anything */
  public Robbie_GLEventListener(Camera camera) {
    this.camera = camera;
    // Start front-centre, looking at the middle of the walls.
    // setPosition first, then setTarget (setPosition re-aims at the old target).
    this.camera.setPosition(new Vec3(0, 9, 25));
    this.camera.setTarget(new Vec3(0, 3.5f, 0));
  }
  
  // ***************************************************
  /*
   * METHODS DEFINED BY GLEventListener
   */

  /* Initialisation */
  public void init(GLAutoDrawable drawable) {
    GL3 gl = drawable.getGL().getGL3();
    System.err.println("Chosen GLCapabilities: " + drawable.getChosenGLCapabilities());
    gl.glClearColor(0.0f, 0.0f, 0.0f, 1.0f); 
    gl.glClearDepth(1.0f);
    gl.glEnable(GL.GL_DEPTH_TEST);
    gl.glDepthFunc(GL.GL_LESS);
    gl.glFrontFace(GL.GL_CCW);    // default is 'CCW'
    gl.glEnable(GL.GL_CULL_FACE); // default is 'not enabled'
    gl.glCullFace(GL.GL_BACK);    // default is 'back', assuming CCW
    initialise(gl);
    startTime = getSeconds();
  }
  
  /* Called to indicate the drawing surface has been moved and/or resized  */
  public void reshape(GLAutoDrawable drawable, int x, int y, int width, int height) {
    GL3 gl = drawable.getGL().getGL3();
    gl.glViewport(x, y, width, height);
    float aspect = (float)width/(float)height;
    Mat4 p = Mat4Transform.perspective(45, aspect);
    camera.setPerspectiveMatrix(p);
  }

  /* Draw */
  public void display(GLAutoDrawable drawable) {
    GL3 gl = drawable.getGL().getGL3();
    render(gl);
  }

  /* Clean up memory, if necessary */
  public void dispose(GLAutoDrawable drawable) {
    // GL3 gl = drawable.getGL().getGL3();
    // gl.glDeleteBuffers(1, vertexBufferId, 0);
    // gl.glDeleteVertexArrays(1, vertexArrayId, 0);
    // gl.glDeleteBuffers(1, elementBufferId, 0);
  }


  private Room room;
  private Light light;
  private Mesh skySphere;
  private Shader shaderSky;
  private TextureLibrary textures;
  private Robot robot;

  public void initialise(GL3 gl) {
    createRandomNumbers();

    textures = new TextureLibrary();
    textures.add(gl, "diffuse_container", "assets/textures/container2.jpg");
    textures.add(gl, "specular_container", "assets/textures/white1x1.jpg");
    textures.add(gl, "chequerboard", "assets/textures/chequerboard.jpg");
    textures.add(gl, "cloud", "assets/textures/cloud.jpg");
    textures.add(gl, "sea", "assets/textures/sea.jpg");
    //Photo by <a href="https://unsplash.com/@adamneumann?utm_source=unsplash&amp;utm_medium=referral&amp;utm_content=creditCopyText">Adam Neumann</a> on <a href="https://unsplash.com/photos/sunlight-refracting-through-blue-water-vTu1f4PDUuo?utm_source=unsplash&amp;utm_medium=referral&amp;utm_content=creditCopyText">Unsplash</a>
    textures.add(gl, "wooden_board", "assets/textures/woodboards.jpg");
    //Photo by <a href="https://unsplash.com/@sergeykotenev?utm_source=unsplash&amp;utm_medium=referral&amp;utm_content=creditCopyText">Sergey Kotenev</a> on <a href="https://unsplash.com/photos/a-close-up-view-of-a-wooden-wall-qK1RXVvytAw?utm_source=unsplash&amp;utm_medium=referral&amp;utm_content=creditCopyText">Unsplash</a>
    textures.add(gl, "blue", "assets/textures/blue.png");
    //https://commons.wikimedia.org/wiki/File:Untitled_blue_monochrome.png
    //Photo by <a href="https://unsplash.com/@pict4life?utm_source=unsplash&amp;utm_medium=referral&amp;utm_content=creditCopyText">Pict4life</a> on <a href="https://unsplash.com/photos/a-dark-blue-gradient-background-4jWLWkrwc_0?utm_source=unsplash&amp;utm_medium=referral&amp;utm_content=creditCopyText">Unsplash</a>
    textures.add(gl,"frown","assets/textures/frown.png");
    textures.add(gl,"marble","assets/textures/marble.jpg");
    //Photo by <a href="https://unsplash.com/@pawel_czerwinski?utm_source=unsplash&amp;utm_medium=referral&amp;utm_content=creditCopyText">Pawel Czerwinski</a> on <a href="https://unsplash.com/photos/deep-blue-marbled-abstract-texture-g0eRErPBoTA?utm_source=unsplash&amp;utm_medium=referral&amp;utm_content=creditCopyText">Unsplash</a>
    textures.add(gl, "shell", "assets/textures/turtle_shell.jpg");
    textures.add(gl, "leg", "assets/textures/leg.jpg");
    //Photo by <a href="https://unsplash.com/@ruizra?utm_source=unsplash&amp;utm_medium=referral&amp;utm_content=creditCopyText">Randall  Ruiz</a> on <a href="https://unsplash.com/photos/brown-turtle-swimming-in-ocean-LVnJlyfa7Zk?utm_source=unsplash&amp;utm_medium=referral&amp;utm_content=creditCopyText">Unsplash</a>
    
    textures.add(gl, "beige","assets/textures/beige.png");
    //created on figma

    //Photo by <a href="https://unsplash.com/@ruizra?utm_source=unsplash&amp;utm_medium=referral&amp;utm_content=creditCopyText">Randall  Ruiz</a> on <a href="https://unsplash.com/photos/brown-turtle-swimming-in-ocean-LVnJlyfa7Zk?utm_source=unsplash&amp;utm_medium=referral&amp;utm_content=creditCopyText">Unsplash</a>
    light = new Light(gl, camera);

    room = new Room(gl, light, camera, textures);

    textures.add(gl, "ocean", "assets/textures/ocean.png");

    skySphere = new Mesh(gl, Sphere.vertices, Sphere.indices);
    shaderSky = new Shader(gl, "assets/shaders/vs_standard.txt", 
                              "assets/shaders/fs_standard_e.txt");

    robot = new Robot(gl, camera, light, textures);   
  }
  
  public void render(GL3 gl) {
    gl.glClear(GL.GL_COLOR_BUFFER_BIT | GL.GL_DEPTH_BUFFER_BIT);
    renderSky(gl);
    light.setPosition(getLightPosition()); // changing light position each frame
    light.render(gl);

    room.render(gl);
    robot.render(gl);
  }

  // **********************************
  /* Light
   */

  // The light's position is continually being changed, so needs to be calculated for each frame.
  private Vec3 getLightPosition() {
    double elapsedTime = getSeconds()-startTime;
    float x = 5.0f*(float)(Math.sin(Math.toRadians(elapsedTime*50)));
    float y = 6f;
    float z = 5.0f*(float)(Math.cos(Math.toRadians(elapsedTime*50)));
    // float x = 0f;
    // float y = 9f;
    // float z = 0f;
    return new Vec3(x,y,z);
  }

  // ***************************************************
  /* TIME
   */ 
  
  private double startTime;
  
  private double getSeconds() {
    return System.currentTimeMillis()/1000.0;
  }
  
  // ***************************************************
  /* An array of random numbers
   */ 
  
  private int NUM_RANDOMS = 1000;
  private float[] randoms;
  
  private void createRandomNumbers() {
    randoms = new float[NUM_RANDOMS];
    for (int i=0; i<NUM_RANDOMS; ++i) {
      randoms[i] = (float)Math.random();
    }
  }

  private void renderSky(GL3 gl) {
    Mat4 projectionMatrix = camera.getPerspectiveMatrix();
    Mat4 viewMatrix = camera.getViewMatrix();

    // Center on camera and scale large enough to surround the entire room
    // Mat4 modelMatrix = Mat4.multiply(Mat4Transform.translate(tx,ty,tz), 
    //                                      Mat4Transform.scale(sx,sy,sz));
    Mat4 modelMatrix = new Mat4(1);
    modelMatrix = Mat4.multiply(Mat4Transform.scale(100f, 100f, 100f), modelMatrix);
    modelMatrix = Mat4.multiply(Mat4Transform.translate(camera.getPosition()), modelMatrix);

    Mat4 mvpMatrix = Mat4.multiply(projectionMatrix, Mat4.multiply(viewMatrix, modelMatrix));

    // Render the inside of the sphere behind all other objects
    gl.glDepthMask(false);
    gl.glCullFace(GL.GL_FRONT);

    shaderSky.use(gl);
    shaderSky.setFloatArray(gl, "model", modelMatrix.toFloatArrayForGLSL());
    shaderSky.setFloatArray(gl, "mvpMatrix", mvpMatrix.toFloatArrayForGLSL());

    gl.glActiveTexture(GL.GL_TEXTURE0);
    textures.get("ocean").bind(gl);
    shaderSky.setInt(gl, "first_texture", 0);

    skySphere.render(gl);

    // Restore default culling & depth writing for Light and Room
    gl.glCullFace(GL.GL_BACK);
    gl.glDepthMask(true);
  }

}
