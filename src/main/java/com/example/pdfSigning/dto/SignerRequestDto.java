package com.example.pdfSigning.dto;

import java.util.List;

public class SignerRequestDto {
	private String inputPath;
    private String outputPath;
    private String reason;
    private String location;
    //for single page
   // private int pageIndex;
    private float x;
    private float y;
    private float width;
    private float height;
    //for all the pages in pdf
    private boolean signAllPages;
    //for custom pages
    private List<Integer> customPages;
    private boolean frontendCoordinates;


    
	public String getInputPath() {
		return inputPath;
	}
	public void setInputPath(String inputPath) {
		this.inputPath = inputPath;
	}
	public String getOutputPath() {
		return outputPath;
	}
	public void setOutputPath(String outputPath) {
		this.outputPath = outputPath;
	}
	public String getReason() {
		return reason;
	}
	public void setReason(String reason) {
		this.reason = reason;
	}
	public String getLocation() {
		return location;
	}
	public void setLocation(String location) {
		this.location = location;
	}
//	public int getPageIndex() {
//		return pageIndex;
//	}
//	public void setPageIndex(int pageIndex) {
//		this.pageIndex = pageIndex;
//	}
	public float getX() {
		return x;
	}
	public void setX(float x) {
		this.x = x;
	}
	public float getY() {
		return y;
	}
	public void setY(float y) {
		this.y = y;
	}
	public float getWidth() {
		return width;
	}
	public void setWidth(float width) {
		this.width = width;
	}
	public float getHeight() {
		return height;
	}
	public void setHeight(float height) {
		this.height = height;
	}
	public boolean isSignAllPages() {
		return signAllPages;
	}
	public void setSignAllPages(boolean signAllPages) {
		this.signAllPages = signAllPages;
	}
	public List<Integer> getCustomPages() {
		return customPages;
	}
	public void setCustomPages(List<Integer> customPages) {
		this.customPages = customPages;
	}
	public boolean isFrontendCoordinates() {
		return frontendCoordinates;
	}
	public void setFrontendCoordinates(boolean frontendCoordinates) {
		this.frontendCoordinates = frontendCoordinates;
	}
}
