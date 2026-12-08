CREATE USER IF NOT EXISTS 'atf_reader'@'%' IDENTIFIED BY 'atf-lab-reader';
GRANT SELECT ON eventuate.* TO 'atf_reader'@'%';

-- Initialize-EventuateCleanup.ps1 provisions the separate cleanup account after schema readiness.
