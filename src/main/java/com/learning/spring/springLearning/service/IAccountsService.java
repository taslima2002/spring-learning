package com.learning.spring.springLearning.service;

import com.learning.spring.springLearning.dto.CustomerDto;

// we use the I for those interface where we will have a implementation
public interface IAccountsService {

	void createAccount(CustomerDto custDto);
	CustomerDto fetchAccountDetails(String mobileNumber);
	boolean updateAccount(CustomerDto custDto);
    boolean deleteAccount(String mobileNumber);

}
