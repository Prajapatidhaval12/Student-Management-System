package com.example.demo;

import org.springframework.data.jpa.repository.*;
//import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
	User findByEmail(String email);
	List<User> findByIsdeleted(Boolean isdeleted);
	
	/*
	 * @Query(value = "SELECT name FROM role WHERE id IN (" +
	 * "SELECT roleid FROM userrole WHERE userid IN (" +
	 * "SELECT id FROM user WHERE email = :email))", nativeQuery = true)
	 */
//	List<String> findRoleNamesByUserEmail(@Param("email") String email);

}