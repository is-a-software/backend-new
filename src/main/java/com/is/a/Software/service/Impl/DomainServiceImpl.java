package com.is.a.Software.service.Impl;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.is.a.Software.dto.CreateDomainDto;
import com.is.a.Software.dto.DomainDto;
import com.is.a.Software.entity.Domain;
import com.is.a.Software.entity.User;
import com.is.a.Software.exception.DomainNotFound;
import com.is.a.Software.exception.UserNotFoundException;
import com.is.a.Software.repository.DomainRepository;
import com.is.a.Software.repository.UserRepository;
import com.is.a.Software.service.DomainSerivce;

@Service
public class DomainServiceImpl implements DomainSerivce {
	

	
	private DomainRepository domainRepo;
	private ModelMapper modelmapper;
	private UserRepository userRepo;

	
	public DomainServiceImpl(DomainRepository domainRepo, ModelMapper modelmapper, UserRepository userRepo) {
		super();
		this.domainRepo = domainRepo;
		this.modelmapper = modelmapper;
		this.userRepo = userRepo;
	}


	@Override
	public List<DomainDto> getUserDomains(String email) {
		User user = userRepo.findByEmail(email).orElseThrow(() -> new UserNotFoundException("user not found exception"));
		List<Domain>  domaindto = domainRepo.findByUser(user);
		List<DomainDto> domainDto = domaindto.stream().map(d -> modelmapper.map(d, DomainDto.class) ).toList();
		return domainDto;
	}


	@Override
	public DomainDto createDomain(CreateDomainDto createDomain, String email) {
		
		User user = userRepo.findByEmail(email).orElseThrow(() -> new UserNotFoundException("user not exception"));
		Domain domain = modelmapper.map(createDomain, Domain.class);
	    domain.setUser(user);
		Domain save = domainRepo.save(domain);
		return modelmapper.map(save, DomainDto.class);
	}


	@Override
	public void deleteDomain(String email, int domainId) {
		Domain domain = domainRepo.findById(domainId).orElseThrow(() -> new DomainNotFound("Domain not exist"));
		
		if(!domain.getUser().getEmail().equals(email)) {
			throw new UserNotFoundException("User not Exist");
		}
		
		domainRepo.delete(domain);
		
	}








}
