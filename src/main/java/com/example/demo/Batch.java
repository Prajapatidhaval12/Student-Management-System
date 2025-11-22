package com.example.demo;
import jakarta.persistence.*;

@Entity
@Table(name = "term")
public class Batch {

	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private int sem;
	private int tclass;
	private Long termid;
	private Long brid;
	private Boolean isactive = true;
	
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public int getSem() {
		return sem;
	}
	public void setSem(int sem) {
		this.sem = sem;
	}
	public int getTclass() {
		return tclass;
	}
	public void setTclass(int tclass) {
		this.tclass = tclass;
	}
	public Long getTermid() {
		return termid;
	}
	public void setTermid(Long termid) {
		this.termid = termid;
	}
	public Long getBrid() {
		return brid;
	}
	public void setBrid(Long brid) {
		this.brid = brid;
	}
	public Boolean getIsactive() {
		return isactive;
	}
	public void setIsactive(Boolean isactive) {
		this.isactive = isactive;
	}
	
}
