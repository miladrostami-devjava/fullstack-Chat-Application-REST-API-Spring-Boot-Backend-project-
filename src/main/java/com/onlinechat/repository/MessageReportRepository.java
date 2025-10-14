package com.onlinechat.repository;

import com.onlinechat.domain.model.MessageReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface MessageReportRepository extends JpaRepository<MessageReport, UUID> { }
