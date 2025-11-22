package com.example.demo;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;

public class ExamController {
	
	@Autowired
    private BranchRepository branchRepo;

	public String showBranches(Model model)
	  {
		  List<Branch> branches = branchRepo.findAll();
		  model.addAttribute("branches", branches);
		  return "fragments/branch :: content";
	  }
	
}
