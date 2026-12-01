import gmaths.*;

import java.nio.*;
import com.jogamp.common.nio.*;
import com.jogamp.opengl.*;
import com.jogamp.opengl.util.*;
import com.jogamp.opengl.util.awt.*;
import com.jogamp.opengl.util.glsl.*;
import com.jogamp.opengl.util.texture.*;
import com.jogamp.opengl.util.texture.awt.*;
import com.jogamp.opengl.util.texture.spi.JPEGImage;



public class Robot {

  private Camera camera;
  private Light light;

  private Model footModel;
  private Model turtleShell;
  private Model turtleSkin;

  private SGNode robotRoot;
  private float xPosition = -7f;
  private float zPosition = 5f;
  private SGTransformNode robotMoveTranslate, legPivot,legPivot2;
   
  public Robot(GL3 gl, Camera cameraIn, Light lightIn, 
                TextureLibrary textures) {

    this.camera = cameraIn;
    this.light = lightIn;

    footModel = makeSphere(gl, textures.get("blue"));
    turtleShell = makeSphere(gl, textures.get("shell"));
    turtleSkin = makeSphere(gl, textures.get("leg"));
  

    // robot
    float footScale = 0.5f;
    float bodyWidth = 2f;
    float bodyHeight = 0.5f;
    float bodyDepth = 3f;
    float legWidth = 1.25f;
    float legHeight = 0.25f;
    float legDepth = 0.5f;
    robotRoot = new SGNameNode("root");
    robotMoveTranslate = new SGTransformNode("robot transform",Mat4Transform.translate(xPosition,0,zPosition));
    
    SGTransformNode robotTranslate = new SGTransformNode("robot transform",Mat4Transform.translate(0,0,0));
    
    // make pieces
    SGNameNode body = makeTurtleBody(gl, bodyWidth,bodyHeight,bodyDepth, turtleShell);
    SGNameNode foot = makeFoot(gl, 0, footScale, footModel);
    SGNameNode leg1 = makeLeg1(gl, bodyWidth, bodyHeight, legHeight, legWidth, legDepth, turtleSkin);
    SGNameNode leg2 = makeLeg2(gl, bodyWidth, bodyHeight, legHeight, legWidth, legDepth, turtleSkin);
    SGNameNode leg3 = makeLeg3(gl, bodyWidth, bodyHeight, legHeight, legWidth-0.5f, legDepth, turtleSkin);
    SGNameNode leg4 = makeLeg4(gl, bodyWidth, bodyHeight, legHeight, legWidth-0.5f, legDepth, turtleSkin);
    
    //Once all the pieces are created, then the whole robot can be created.
    robotRoot.addChild(robotMoveTranslate);
      robotMoveTranslate.addChild(robotTranslate);
        robotTranslate.addChild(foot);
        robotTranslate.addChild(body);
          body.addChild(leg1);
          body.addChild(leg2);
          body.addChild(leg3);
          body.addChild(leg4);
    
    robotRoot.update();  // IMPORTANT - don't forget this

  }

  private Model makeSphere(GL3 gl, Texture diffuse) {
    String name= "sphere";
    Mesh mesh = new Mesh(gl, Sphere.vertices.clone(), Sphere.indices.clone());
    Mat4 modelMatrix = new Mat4(1);
    Shader shader = new Shader(gl, "assets/shaders/vs_standard.txt", 
                                 "assets/shaders/fs_standard_d.txt");
    Material material = new Material();
    material.setDiffuseMap(diffuse);
    material.setSpecularMap(null);
    material.setEmissionMap(null);
    Renderer renderer = new Renderer();
    Model sphere = new Model(name, mesh, modelMatrix, shader, material, renderer, light, camera);
    return sphere;
  } 

  
  private SGNameNode makeTurtleBody(GL3 gl, float bodyWidth, float bodyHeight, float bodyDepth, Model sphere) {
    SGNameNode body = new SGNameNode("body");
    Mat4 m = new Mat4(1);
    m = Mat4.multiply(m, Mat4Transform.rotateAroundX(90)); 
    m = Mat4.multiply(m, Mat4Transform.scale(bodyWidth,bodyDepth,bodyHeight));
    m = Mat4.multiply(m, Mat4Transform.translate(0,0,-1.5f));
    SGTransformNode bodyTransform = new SGTransformNode("body transform", m);
    SGModelNode bodyShape = new SGModelNode("sphere(body)", sphere);
    body.addChild(bodyTransform);
    bodyTransform.addChild(bodyShape);
    return body;
  }

  private SGNameNode makeFoot(GL3 gl, float bodyHeight, float footScale, Model sphere) {
    SGNameNode foot = new SGNameNode("foot");
    Mat4 m = new Mat4(1);
    m = Mat4.multiply(m, Mat4Transform.translate(0, 0, 0));
    m = Mat4.multiply(m, Mat4Transform.rotateAroundY(180));  // as sphere u,v coordinates need rotating 180 degrees to bring texture to front 
    m = Mat4.multiply(m, Mat4Transform.scale(footScale, footScale, footScale));
    m = Mat4.multiply(m, Mat4Transform.translate(0, 0.5f, 0));
    SGTransformNode footTransform = new SGTransformNode("foot transform", m);
    SGModelNode footShape = new SGModelNode("Sphere(foot)", sphere);
    foot.addChild(footTransform);
    footTransform.addChild(footShape);
    return foot;
  }

  private SGNameNode makeLeg1(GL3 gl, float bodyWidth, float bodyHeight, float legHeight, float legWidth,float legDepth, Model sphere) {
    SGNameNode leg1 = new SGNameNode("leg 1");
    SGTransformNode leg1Translate = new SGTransformNode("leg 1 translate", 
                                          Mat4Transform.translate((bodyWidth*0.5f)+(legDepth*0.5f),bodyHeight,0));
    // leg1Pivot is a class attribute with a transform that changes over time
    legPivot = new SGTransformNode("leg1 rotate",Mat4Transform.rotateAroundX(90));
    legPivot2 = new SGTransformNode("leg1 rotate",Mat4Transform.rotateAroundZ(30));
    Mat4 m = new Mat4(1);
    m = Mat4.multiply(m, Mat4Transform.scale(legDepth,legWidth,legHeight));
    m = Mat4.multiply(m, Mat4Transform.translate(-1.2f,-0.7f,-0.5f));
    SGTransformNode leg1Scale = new SGTransformNode("leg1 scale", m);
    SGModelNode leg1Shape = new SGModelNode("sphere(leg 1)", sphere); 
    leg1.addChild(leg1Translate);
    leg1Translate.addChild(legPivot);
    legPivot.addChild(legPivot2);
    legPivot2.addChild(leg1Scale);
    leg1Scale.addChild(leg1Shape);
    return leg1;
  }

  private SGNameNode makeLeg2(GL3 gl, float bodyWidth, float bodyHeight, float legHeight, float legWidth,float legDepth, Model sphere) {
    SGNameNode leg1 = new SGNameNode("leg 1");
    SGTransformNode leg1Translate = new SGTransformNode("leg 1 translate", 
                                          Mat4Transform.translate((bodyWidth*0.5f)+(legDepth*0.5f),bodyHeight,0));
    // leg1Pivot is a class attribute with a transform that changes over time
    legPivot = new SGTransformNode("leg1 rotate",Mat4Transform.rotateAroundX(90));
    legPivot2 = new SGTransformNode("leg1 rotate",Mat4Transform.rotateAroundZ(150));
    Mat4 m = new Mat4(1);
    m = Mat4.multiply(m, Mat4Transform.scale(legDepth,legWidth,legHeight));
    m = Mat4.multiply(m, Mat4Transform.translate(3f,1.75f,-0.5f));
    SGTransformNode leg1Scale = new SGTransformNode("leg1 scale", m);
    SGModelNode leg1Shape = new SGModelNode("sphere(leg 1)", sphere); 
    leg1.addChild(leg1Translate);
    leg1Translate.addChild(legPivot);
    legPivot.addChild(legPivot2);
    legPivot2.addChild(leg1Scale);
    leg1Scale.addChild(leg1Shape);
    return leg1;
  }

private SGNameNode makeLeg3(GL3 gl, float bodyWidth, float bodyHeight, float legHeight, float legWidth,float legDepth, Model sphere) {
    SGNameNode leg1 = new SGNameNode("leg 1");
    SGTransformNode leg1Translate = new SGTransformNode("leg 1 translate", 
                                          Mat4Transform.translate((bodyWidth*0.5f)+(legDepth*0.5f),bodyHeight,0));
    // leg1Pivot is a class attribute with a transform that changes over time
    legPivot = new SGTransformNode("leg1 rotate",Mat4Transform.rotateAroundX(90));
    legPivot2 = new SGTransformNode("leg1 rotate",Mat4Transform.rotateAroundZ(60));
    Mat4 m = new Mat4(1);
    m = Mat4.multiply(m, Mat4Transform.scale(legDepth,legWidth,legHeight));
    m = Mat4.multiply(m, Mat4Transform.translate(0f,3.25f,-0.5f));
    SGTransformNode leg1Scale = new SGTransformNode("leg1 scale", m);
    SGModelNode leg1Shape = new SGModelNode("sphere(leg 1)", sphere); 
    leg1.addChild(leg1Translate);
    leg1Translate.addChild(legPivot);
    legPivot.addChild(legPivot2);
    legPivot2.addChild(leg1Scale);
    leg1Scale.addChild(leg1Shape);
    return leg1;
  }
  private SGNameNode makeLeg4(GL3 gl, float bodyWidth, float bodyHeight, float legHeight, float legWidth,float legDepth, Model sphere) {
    SGNameNode leg1 = new SGNameNode("leg 1");
    SGTransformNode leg1Translate = new SGTransformNode("leg 1 translate", 
                                          Mat4Transform.translate((bodyWidth*0.5f)+(legDepth*0.5f),bodyHeight,0));
    // leg1Pivot is a class attribute with a transform that changes over time
    legPivot = new SGTransformNode("leg1 rotate",Mat4Transform.rotateAroundX(90));
    legPivot2 = new SGTransformNode("leg1 rotate",Mat4Transform.rotateAroundZ(120));
    Mat4 m = new Mat4(1);
    m = Mat4.multiply(m, Mat4Transform.scale(legDepth,legWidth,legHeight));
    m = Mat4.multiply(m, Mat4Transform.translate(2.25f,-0.5f,-0.5f));
    SGTransformNode leg1Scale = new SGTransformNode("leg1 scale", m);
    SGModelNode leg1Shape = new SGModelNode("sphere(leg 1)", sphere); 
    leg1.addChild(leg1Translate);
    leg1Translate.addChild(legPivot);
    legPivot.addChild(legPivot2);
    legPivot2.addChild(leg1Scale);
    leg1Scale.addChild(leg1Shape);
    return leg1;
  }

  public void render(GL3 gl) {
    robotRoot.draw(gl);
  }

  public void incXPosition() {
    xPosition += 0.5f;
    if (xPosition>5f) xPosition = 5f;
    updateMove();
  }
   
  public void decXPosition() {
    xPosition -= 0.5f;
    if (xPosition<-5f) xPosition = -5f;
    updateMove();
  }
 
  private void updateMove() {
    robotMoveTranslate.setTransform(Mat4Transform.translate(xPosition,0,zPosition));
    robotMoveTranslate.update();
  }

  // only does left arm
  public void updateAnimation(double elapsedTime) {
    // float rotateAngle = 180f+90f*(float)Math.sin(elapsedTime);
    // leg1Pivot.setTransform(Mat4Transform.rotateAroundX(rotateAngle));
    // leg1Pivot.update();
  }

  public float getMaxSwingTime() {
    return -1f;
  }

  // public void loweredArms() {
  //   leg1Pivot.setTransform(Mat4Transform.rotateAroundX(180));
  //   leg1Pivot.update();
  //   rightArmRotate.setTransform(Mat4Transform.rotateAroundX(180));
  //   rightArmRotate.update();
  // }

  // public void forwardArms() {
  //   leg1Pivot.setTransform(Mat4Transform.rotateAroundX(90));
  //   leg1Pivot.update();
  //   rightArmRotate.setTransform(Mat4Transform.rotateAroundX(90));
  //   rightArmRotate.update();
  // }

  public void dispose(GL3 gl) {
    // sphere.dispose(gl);
    // cube.dispose(gl);
    // cube2.dispose(gl);
  }
}