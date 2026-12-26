Products = the leaves (DbConnection, UpsertSqlBuilder).
Abstract Factory = the contract for one compatible combination (DatabaseFactory).
Concrete Factory = one specific vendor's combination (PostgresFactory, MySqlFactory).
Caller / Dispatcher (KeyValueRepository) = knows only the DatabaseFactory and the product interfaces — never a concrete class.


Products (leaves): NotificationClient, TemplateRenderer.
Abstract Factory (combination contract): NotificationFactory.
Concrete Factory (one vendor's combination): EmailNotificationFactory (SMTP + HTML), SlackNotificationFactory (Webhook + Block Kit JSON).
Caller / Dispatcher: NotificationDispatcher — knows only NotificationFactory and the two product interfaces, never any concrete class.
