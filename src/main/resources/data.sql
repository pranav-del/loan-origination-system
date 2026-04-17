-- Seed agents with a hierarchy: Manager → Agents → Sub-agent
INSERT IGNORE INTO agents (agent_id, name, manager_id, is_available) VALUES
(1, 'Ravi Kumar', NULL, TRUE),
(2, 'Sneha Patil', 1, TRUE),
(3, 'Amit Sharma', 1, TRUE),
(4, 'Priya Desai', 2, TRUE);
