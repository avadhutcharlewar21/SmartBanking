package com.bank.customer;

public class Customer {
    
	private String name;
	private String dob;
	private String mobile;
	private String email;
	private String address;
	private String pan;
	private String aadhar;
	private double initialDeposit;
	private String pin;
	
	public Customer() {
		super();
	}
	
	public Customer(String name, String dob, String mobile, String email, String address, String aadhar,  double initialDeposit, String pin)
	{
		this.name=name;
		this.dob=dob;
		this.mobile=mobile;
		this.email=email;
		this.address=address;
		this.aadhar=aadhar;
		this.pan=pan;
		this.initialDeposit=initialDeposit;
		this.pin=pin;
	}
	
	

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDob() {
		return dob;
	}

	public void setDob(String dob) {
		this.dob = dob;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getPan() {
		return pan;
	}

	public void setPan(String pan) {
		this.pan = pan;
	}

	public String getAadhar() {
		return aadhar;
	}

	public void setAadhar(String aadhar) {
		this.aadhar = aadhar;
	}

	public double getInitialDeposit() {
		return initialDeposit;
	}

	public void setInitialDeposit(double initialDeposit) {
		this.initialDeposit = initialDeposit;
	}

	public String getPin() {
		return pin;
	}

	public void setPin(String pin) {
		this.pin = pin;
	}

}	