package com.learning.spring.springLearning.impl;

import java.time.LocalDateTime;
import java.util.Optional;

import java.util.Random;

import org.springframework.stereotype.Service;

import com.learning.spring.springLearning.Mapper.AccountsMapper;
import com.learning.spring.springLearning.Mapper.CustomerMapper;
import com.learning.spring.springLearning.constants.AccountsConstants;
import com.learning.spring.springLearning.dto.AccountsDto;
import com.learning.spring.springLearning.dto.CustomerDto;
import com.learning.spring.springLearning.entity.Accounts;
import com.learning.spring.springLearning.entity.Customer;
import com.learning.spring.springLearning.exception.CustomerAlreadyExistsException;
import com.learning.spring.springLearning.exception.ResourseNotFoundException;
import com.learning.spring.springLearning.repository.AccountsRepo;
import com.learning.spring.springLearning.repository.CustomerRepo;
import com.learning.spring.springLearning.service.IAccountsService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AccountServiceImpl implements IAccountsService{
	private AccountsRepo accountRepo;
	private CustomerRepo customerRepo;
	
	@Override
	public void createAccount(CustomerDto customerDto) {
		Customer customer= CustomerMapper.mapToCustomer(customerDto, new Customer());
		Optional<Customer> optionalCustomer=customerRepo.findByMobileNumber(customerDto.getMobileNumber());
		if(optionalCustomer.isPresent()) {
			throw new CustomerAlreadyExistsException("Customer Already Registered with given mobile number " +customerDto.getMobileNumber());
		}
		
		customerRepo.save(customer);
		customer.setCreatedAt(LocalDateTime.now());
		customer.setCreatedBy("Anonymous");
		Customer savedCustomer=customerRepo.save(customer);
		accountRepo.save(createNewAccount(savedCustomer));
	}

	private Accounts createNewAccount(Customer customer) {
		Accounts newAccount= new Accounts();
		newAccount.setCustomerId(customer.getCustomerId());
		long randomAcNumber=10000000000L +new Random().nextInt(900000000);
		newAccount.setAccountNumber(randomAcNumber);
		newAccount.setAccountType(AccountsConstants.SAVINGS);
		newAccount.setBranchAddress(AccountsConstants.ADDRESS);
		newAccount.setCreatedAt(LocalDateTime.now());
		newAccount.setCreatedBy("Anonymous");
		return newAccount;
	}
	@Override
	public CustomerDto fetchAccountDetails(String mobileNUmber) {
		Customer customer=customerRepo.findByMobileNumber(mobileNUmber).orElseThrow(
				()-> new ResourseNotFoundException("Customer", "mobileNumber", mobileNUmber)
				);
		Accounts account=accountRepo.findByCustomerId(customer.getCustomerId()).orElseThrow(
				()-> new ResourseNotFoundException("Account", "customerId",String.valueOf(customer.getCustomerId()))
				);
		CustomerDto customerDto = CustomerMapper.mapToCustomerDto(customer, new CustomerDto());
        customerDto.setAccountsDto(AccountsMapper.mapToAccountsDto(account, new AccountsDto()));
        return customerDto;
		
	}
	@Override
	public boolean updateAccount(CustomerDto custDto) {
		boolean isUpdated = false;
        AccountsDto accountsDto = custDto.getAccountsDto();
        if(accountsDto !=null ){
            Accounts accounts = accountRepo.findById(accountsDto.getAccountNumber()).orElseThrow(
                    () -> new ResourseNotFoundException("Account", "AccountNumber", String.valueOf(accountsDto.getAccountNumber()))
            );
            AccountsMapper.mapToAccounts(accountsDto, accounts);
            accounts = accountRepo.save(accounts);

            Long customerId = accounts.getCustomerId();
            Customer customer = customerRepo.findById(customerId).orElseThrow(
                    () -> new ResourseNotFoundException("Customer", "CustomerID", customerId.toString())
            );
            CustomerMapper.mapToCustomer(custDto,customer);
            customerRepo.save(customer);
            isUpdated = true;
        }
        return  isUpdated;
    }
	 @Override
	    public boolean deleteAccount(String mobileNumber) {
	        Customer customer = customerRepo.findByMobileNumber(mobileNumber).orElseThrow(
	                () -> new ResourseNotFoundException("Customer", "mobileNumber", mobileNumber)
	        );
	        accountRepo.deleteByCustomerId(customer.getCustomerId());
	        customerRepo.deleteById(customer.getCustomerId());
	        return true;
	    }

		
	}

