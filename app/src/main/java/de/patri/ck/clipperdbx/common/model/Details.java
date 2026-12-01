package de.patri.ck.clipperdbx.common.model;

import java.io.Serializable;

public class Details implements Serializable {
	
  public int     item_id;
  public int item_set_id;
	
  public String set_name;
  public String set_image;
  public String set_own;
  public String set_tags;
  public String set_cap;
  public String set_pin;

  public String name;
  public String image;
  public String own;
  public String tags;
  public String datum;
  public String lastedit;
	
  public Details(int item_id, int item_set_id, String set_name, String name, String image, String own, String datum, String lastedit) {
	this.item_id      = item_id;
	this.item_set_id  = item_set_id;
	this.set_name     = set_name;
	this.name         = name;
	this.image        = image;
	this.own          = own;
	this.datum        = datum;
	this.lastedit     = lastedit;
  }
	
	public int getItemId() {
		return item_id;
	}
	public void setItemId(int item_id) {
		this.item_id = item_id;
	}
	
	public int getSetId() {
		return item_set_id;
	}
	public void setSetId(int item_set_id) {
		this.item_set_id = item_set_id;
	}
	
	public String getSetName() {
		return set_name;
	}
	public void setSetName(String set_name) {
		this.set_name = set_name;
	}
	
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	
	public String getImage() {
		return image;
	}
	public void setImage(String image) {
		this.image = image;
	}
	
	public String getOwn() {
		return own;
	}
	public void setOwn(String own) {
		this.own = own;
	}
	
	
	
	public String getDatum() {
		return datum;
	}
	public void setDatum(String datum) {
		this.datum = datum;
	}
	
	public String getLastEdit() {
		return lastedit;
	}
	public void setLastEdit(String lastedit) {
		this.lastedit = lastedit;
	}
	
}