package com.example.demo;

import jakarta.persistence.*;

@Entity
@Table(name = "division")

public class Division {
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String name;
	private int prbatch;
	private int tubatch;
	private Boolean isactive = true;
	
	
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public int getPrbatch() {
		return prbatch;
	}
	public void setPrbatch(int prbatch) {
		this.prbatch = prbatch;
	}
	public int getTubatch() {
		return tubatch;
	}
	public void setTubatch(int tubatch) {
		this.tubatch = tubatch;
	}
	public Boolean getIsactive() {
		return isactive;
	}
	public void setIsactive(Boolean isactive) {
		this.isactive = isactive;
	}

}
