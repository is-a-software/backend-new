package com.is.a.Software.service.Impl;

import java.util.List;
import java.util.Optional;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.is.a.Software.dto.DnsRecordsDto;

import com.is.a.Software.entity.DnsRecords;
import com.is.a.Software.entity.Domain;
import com.is.a.Software.exception.DomainNotFound;
import com.is.a.Software.exception.UserNotFoundException;
import com.is.a.Software.repository.DnsRepository;
import com.is.a.Software.repository.DomainRepository;
import com.is.a.Software.service.DnsService;

@Service
public class DnsRecordsServiceImpl implements DnsService {

	private DomainRepository domainRepo;
	private DnsRepository dnsRepo;
	private ModelMapper modelmapper;

	public DnsRecordsServiceImpl(DomainRepository domainRepo, DnsRepository dnsRepo, ModelMapper modelmapper) {
		super();
		this.domainRepo = domainRepo;
		this.dnsRepo = dnsRepo;
		this.modelmapper = modelmapper;
	}

	@Override
	public DnsRecordsDto createRecord(int domainId, DnsRecordsDto dto, String email) {
		Domain domain = domainRepo.findById(domainId).orElseThrow(() -> new DomainNotFound("Domain Not Found"));

		if (!domain.getUser().getEmail().equals(email)) {
			throw new UserNotFoundException("Unauthorized");
		}

		DnsRecords dnsRecords = modelmapper.map(dto, DnsRecords.class);
	
		dnsRecords.setDomain(domain);
		DnsRecords dnssave = dnsRepo.save(dnsRecords);

		DnsRecordsDto dnsDto = modelmapper.map(dnssave, DnsRecordsDto.class);

		return dnsDto;

	}

	@Override
	public List<DnsRecordsDto> getRecords(int domainId, String email) {
		Domain domain = domainRepo.findById(domainId).orElseThrow(() -> new DomainNotFound("Domain not exist"));
		if (!domain.getUser().getEmail().equals(email)) {
			throw new UserNotFoundException("User Not Found");
		}
		List<DnsRecords> dnsRecord = dnsRepo.findByDomain(domain);

		List<DnsRecordsDto> dns = dnsRecord.stream().map(dom -> modelmapper.map(dom, DnsRecordsDto.class)).toList();

		return dns;
	}

	@Override
	public DnsRecordsDto updateRecord(int recordId, DnsRecordsDto dto, String email) {

		DnsRecords dnsRecords = dnsRepo.findById(recordId).orElseThrow(() -> new RuntimeException("Record Not Found"));

		if (!dnsRecords.getDomain().getUser().getEmail().equals(email)) {
			throw new UserNotFoundException("User Not Found");
		}

		dnsRecords.setType(dto.getType());
		dnsRecords.setName(dto.getName());
		dnsRecords.setValue(dto.getValue());
		dnsRecords.setTtl(dto.getTtl());

		DnsRecords saved = dnsRepo.save(dnsRecords);

		return modelmapper.map(saved, DnsRecordsDto.class);
	}

	
	@Override
	public void deleteRecord(int recordId, String email) {

		DnsRecords dnsRecord = dnsRepo.findById(recordId).orElseThrow(() -> new RuntimeException("record not foudn"));

		if (!dnsRecord.getDomain().getUser().getEmail().equals(email)) {
			throw new UserNotFoundException("User Not Found");
		}

		dnsRepo.delete(dnsRecord);

	}

}
