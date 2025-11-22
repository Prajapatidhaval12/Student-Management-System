package com.example.demo;

import java.io.File;
import java.io.IOException;
import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import jakarta.servlet.http.HttpSession;

import org.apache.commons.io.FilenameUtils;
import org.hibernate.Hibernate;
import org.springframework.ui.Model; 

@Controller
public class UserController {
	
	private static String LOGGED_IN_USER_ROLE = "loggedInUserRole";
	private static String LOGGED_IN_USER = "loggedInUser";

	@Autowired
    private PasswordEncoder passwordEncoder;
	
	@Autowired
    private UserRepository userRepo;

	@Autowired
    private RoleRepository roleRepo;
	
	@Autowired
	private BranchRepository branchRepo;
	
	@Autowired
	private CourseRepository courseRepo;
	
	@Autowired
	private TermRepository termRepo;
	
	@Autowired
	private DivisionRepository divisionRepo;
	
	
	@GetMapping("/")
	public String showForm(Model model) {
	    model.addAttribute("user", new User()); 
	    return "login";
	}
	
	@GetMapping("/signup")
	public String showSignupPage(Model model) {
		model.addAttribute("user", new User()); 
		return "index";
	}
	
	@PostMapping("/adduser")
	public String addUser(@ModelAttribute User user, @RequestParam(required = false) String roleId, 
			@RequestParam("image") MultipartFile image, Model model) throws IOException
	{
				
		if (userRepo.findByEmail(user.getEmail()) != null) {
	        model.addAttribute("error", "Email already registered!");
	        return "index";
	    }
		
		String hashedPassword = passwordEncoder.encode(user.getPassword());
		user.setPassword(hashedPassword);
		  
	    User savedUser = userRepo.save(user);
		
	    String uploadDir = "E:/images/";
		
		//Remove add add it to js
		/*
		 * String fileExtension =
		 * FilenameUtils.getExtension(imageFile.getOriginalFilename()).toLowerCase(); if
		 * (!fileExtension.equals("jpg") && !fileExtension.equals("jpeg")) {
		 * model.addAttribute("error", "Only jpg and jpeg images allowed!"); return
		 * "indecx"; }
		 * 
		 * userRepo.save(user);
		 */
        
        String filename = savedUser.getId() + "." + FilenameUtils.getExtension(image.getOriginalFilename());
        File saveFile = new File(uploadDir + filename);
        image.transferTo(saveFile);
        savedUser.setImagepath(filename);
        
                        
        UserRole userRole = new UserRole();
        
        if(roleId != null)
        {        
	        Optional<Role> optionalRole = roleRepo.findById(Long.parseLong(roleId));
	        Role role = optionalRole.get();
        
	        userRole.setRole(role);
        } else {
        	Optional<Role> optionalRole = roleRepo.findById(3L);
            Role role = optionalRole.get();
            userRole.setRole(role);
        }
        
        
        userRole.setUser(savedUser);
        savedUser.setUserRoles(new ArrayList<>());
        savedUser.getUserRoles().add(userRole);
    
        
        userRepo.save(savedUser);
        
        if(roleId == null)
        {
        	return "login";
        }
        return "redirect:/dashboard";
	}
	
	@GetMapping("/login")
	public String showLoginForm()
	{
		return "login";
	}
	
	@PostMapping("/login")
	public String loginUser(@RequestParam String email, @RequestParam String password, HttpSession session, Model model) {
	
		User user = userRepo.findByEmail(email);
				
		if(user == null) {
			model.addAttribute("error", "User Not Found");
			return "login";
		}
		
		Hibernate.initialize(user.getUserRoles());
		
		if (passwordEncoder.matches(password, user.getPassword())) {
            session.setAttribute(LOGGED_IN_USER, user); 
            session.setAttribute(LOGGED_IN_USER_ROLE, user.getUserRoles().get(0).getRole().getName());
            
//			model.addAttribute("loggedInUser", session.getAttribute("loggedInUser"));

            return "redirect:/dashboard";
        } else {
            model.addAttribute("error", "Invalid password");
            return "login";
        }
	}
	
	  @GetMapping("/dashboard")
	    public String showDashboard(HttpSession session, Model model) {
	        User user = (User) session.getAttribute(LOGGED_IN_USER);
	        
	        if (user == null) {
	            return "redirect:/login";
	        }
	        model.addAttribute("user", user);
	        model.addAttribute("role",session.getAttribute(LOGGED_IN_USER_ROLE));
	        model.addAttribute("roles", roleRepo.findAll());
	        
//	        System.out.println("\n\n\n\n" + user.getId() + "\n\n\n\n");
	        return "dashboard";
	    }
	  
	   @GetMapping("/dashboard_content")
	     public String dashboardContent(Model model, HttpSession session) {
		   User loggedInUser = (User) session.getAttribute("loggedInUser");
		    if (loggedInUser == null) {
		        return "redirect:/login";
		    }
	    
			/*
			 * List<String> roles =
			 * userRepo.findRoleNamesByUserEmail(loggedInUser.getEmail());
			 * model.addAttribute("roles", roles);
			 */
		    
//		    if (roles.contains("ADMIN")) {
		    
		    	
		    	if (loggedInUser.getUserRoles().get(0).getRole().getName().equalsIgnoreCase("ADMIN")) {
		    	    List<User> activeUsers = userRepo.findByIsdeleted(false);
		    	    model.addAttribute("roles",roleRepo.findAll());
		    	    model.addAttribute("users", activeUsers);
		    	    model.addAttribute("loggedInUserId", loggedInUser.getId());

		    	} else {
		    	    model.addAttribute("users", List.of(loggedInUser));
		    	    model.addAttribute("loggedInUserId", loggedInUser.getId());
		    	}

		        
		        
				/*
				 * } else { List<User> singleUserList = new ArrayList<>();
				 * singleUserList.add(loggedInUser); model.addAttribute("users",
				 * singleUserList); }
				 */
		    
		    return "fragments/dashboard_content :: content";
	     }
	   
	   @GetMapping("/fragments/exam")
	    public String exam(Model model) {
		    model.addAttribute("term", termRepo.findAll());
		    model.addAttribute("branch",branchRepo.findAll());
	        return "fragments/exam :: content";
	    }

	    @GetMapping("/fragments/event")
	    public String event() {
	        return "fragments/event :: content";
	    }

	    @GetMapping("/fragments/attendance")
	    public String attendance() {
	        return "fragments/attendance :: content";
	    }

	  
	  @GetMapping("/logout")
	  public String logout(HttpSession session) {
	      session.invalidate(); // clear the session (logs user out)
	      return "redirect:/login"; // redirect to login page
	  }
	  
	  @GetMapping("/update/{id}")
	  public String editData(@PathVariable Long id, Model model, HttpSession session) {
		  User user = userRepo.findById(id).orElse(null);
		  if(user == null)
		  {
			  return "login";
		  }
		  model.addAttribute("user",user);
		  
		  User refreshedUser = userRepo.findById(user.getId()).orElse(null);
		  session.setAttribute("loggedInUser", refreshedUser);
		  return "redirect:/dashboard";
	  }
	  
	  @PostMapping("/update")
	  public String updateUser(@RequestParam(value = "image", required = false) MultipartFile image , 
			  @RequestParam("password") String password, @ModelAttribute User updatedUser) throws IOException
	  {
		  
		  if (password != null && !password.trim().isEmpty()) {
		        updatedUser.setPassword(passwordEncoder.encode(password));
		  }
		  
		  User savedUser = userRepo.save(updatedUser);
		  
		   if (!image.isEmpty()) {
			    String uploadDir = "E:/images/";
		        String fileExtension = FilenameUtils.getExtension(image.getOriginalFilename()).toLowerCase();

		        if (fileExtension.equals("jpg") || fileExtension.equals("jpeg")) {
		            String filename = savedUser.getId() + "." + fileExtension;
		            File saveFile = new File(uploadDir + filename);
		            image.transferTo(saveFile);

		            savedUser.setImagepath(filename);
		            userRepo.save(savedUser); 
		        }
		    }
		  
		  return "redirect:/dashboard";
	  }
	  
	  @GetMapping("/delete/{id}")
	  public String deleteUser(@PathVariable Long id)
	  {
		  Optional<User> optionalUser = userRepo.findById(id);
		    if (optionalUser.isPresent()) {
		        User user = optionalUser.get();
		        user.setIsdeleted(true);
		        userRepo.save(user);
		    }
		  return "redirect:/dashboard";
	  }
	  
	  @GetMapping("/getuser/{id}")
	  @ResponseBody
	  public User getUser(@PathVariable Long id) {
	      return userRepo.findById(id).orElse(null);
	      
	  }
	  
	  @GetMapping("/branch")
	  public String showBranches(Model model)
	  {
		  List<Branch> branches = branchRepo.findByIsdeleted(false);
		  model.addAttribute("branches", branches);
		  return "fragments/branch :: content";
	  }
	  
	  @GetMapping("/getbranch/{id}")
	  @ResponseBody
	  public Branch getBranch(@PathVariable Long id) {
	      return branchRepo.findById(id).orElse(null);
	  }
	  
	  @PostMapping("/updateBranch")
	  public String updateBranch(@ModelAttribute Branch updateBranch)
	  {
		  branchRepo.save(updateBranch);
		  return "redirect:/dashboard";
		  
	  }
	  
	  @GetMapping("/deletebranch/{id}")
	  public String deleteBranch(@PathVariable Long id)
	  {
		  Optional<Branch> optionalBranch = branchRepo.findById(id);
		    if (optionalBranch.isPresent()) {
		        Branch branch = optionalBranch.get();
		        branch.setIsdeleted(true);
		        branchRepo.save(branch);
		    }
		  return "redirect:/dashboard";
	  }
	  
	  @PostMapping("/addbranch")
	  public String addBranch(@ModelAttribute Branch branch)
	  {
		  branchRepo.save(branch);
		  return "redirect:/dashboard";
		  
	  }
	  
	  @GetMapping("/course")
	  public String showCourses(Model model)
	  {
		  List<Course> courses = courseRepo.findByIsdeleted(false);
		  model.addAttribute("courses", courses);
		  return "fragments/course :: content";
	  }
	  
	  @GetMapping("/getcourse/{id}")
	  @ResponseBody
	  public Course getCourse(@PathVariable Long id) {
	      return courseRepo.findById(id).orElse(null);
	  }
	  
	  @PostMapping("/updateCourse")
	  public String updateCourse(@ModelAttribute Course updateCourse)
	  {
		  courseRepo.save(updateCourse);
		  return "redirect:/dashboard";
		  
	  }
	  
	  @PostMapping("/addcourse")
	  public String addCourse(@ModelAttribute Course course)
	  {
		  courseRepo.save(course);
		  return "redirect:/dashboard";
		  
	  }
	  
	  @GetMapping("/deletecourse/{id}")
	  public String deleteCourse(@PathVariable Long id)
	  {
		  Optional<Course> optionalCourse = courseRepo.findById(id);
		    if (optionalCourse.isPresent()) {
		        Course course = optionalCourse.get();
		        course.setIsdeleted(true);
		        courseRepo.save(course);
		    }
		  return "redirect:/dashboard";
	  }
	  
	  @GetMapping("/user_details")
	  public String userDetails(@ModelAttribute User user, Model model, HttpSession session)
	  {
		  User loggedInUser = (User) session.getAttribute("loggedInUser");
		  User latestUser = userRepo.findById(loggedInUser.getId()).orElse(null);
		  model.addAttribute("loggedInUser", latestUser);
		  
		  return "fragments/user_details :: content";
	  }
	  
	  @GetMapping("/term")
	  public String showTerm(Model model)
	  {
		  List<Term> terms = termRepo.findByIsactive(true);
		  model.addAttribute("terms", terms);
		  return "fragments/term :: content";
	  }
	  
	  @GetMapping("/getterm/{id}")
	  @ResponseBody
	  public Term getTerm(@PathVariable Long id) {
	      return termRepo.findById(id).orElse(null);
	  }
	  
	  
	  @PostMapping("/addterm")
	  public String addTerm(@RequestParam("year") String year, @RequestParam("type") String type, @ModelAttribute Term term)
	  {
		  int code;
		  if(type.equals("Even"))
		  {
			  code =  Integer.parseInt(year.split("-")[0].substring(2) + "2");
		  }
		  else
		  {
			  code =  Integer.parseInt(year.split("-")[0].substring(2) + "1");
		  }
		  
		  term.setCode(code);
		  termRepo.save(term);
		  return "redirect:/dashboard";
		  
	  }
	  
	  @GetMapping("/deleteterm/{id}")
	  public String deleteTerm(@PathVariable Long id)
	  {
		  Optional<Term> optionalTerm = termRepo.findById(id);
		    if (optionalTerm.isPresent()) {
		        Term term = optionalTerm.get();
		        term.setIsactive(false);
		        termRepo.save(term);
		    }
		  return "redirect:/dashboard";
	  }
	  
	  @GetMapping("/batch")
	  public String showBatch(Model model)
	  {
		  model.addAttribute("term", termRepo.findAll());
		  return "fragments/batch :: content";
		  
	  }
	  
	  @PostMapping("/classbatch")
	  public String storeClassBatch(@ModelAttribute Division div, @ModelAttribute Batch batch)
	  {
//		  model.addAttribute("term", termRepo.findAll());
//		  System.out.println(term + div + batch);
		  System.out.println(batch.getClass());
		  return "fragments/batch :: content";
	  }
	  
}

