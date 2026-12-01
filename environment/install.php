<?php
// OrangeHRM 5.9.1's noninteractive installer accepts JSON as YAML.
$path = '/var/www/html/installer/cli_install_config.yaml';
if (is_file('/var/www/html/lib/confs/Conf.php')) {
    exit(0);
}

$config = [
    'database' => [
        'hostName' => 'db',
        'hostPort' => 3306,
        'databaseName' => 'orangehrm',
        'privilegedDatabaseUser' => 'root',
        'privilegedDatabasePassword' => getenv('PLAYGROUND_DB_ROOT_PASSWORD'),
        'useSameDbUserForOrangeHRM' => 'n',
        'orangehrmDatabaseUser' => 'orangehrm_app',
        'orangehrmDatabasePassword' => getenv('PLAYGROUND_APP_DB_PASSWORD'),
        'isExistingDatabase' => 'n',
        'enableDataEncryption' => 'n',
    ],
    'organization' => ['name' => 'ROA Playground', 'country' => 'US'],
    'instance' => ['baseUrl' => getenv('ORANGEHRM_BASE_URL')],
    'admin' => [
        'adminUserName' => getenv('ORANGEHRM_ADMIN_USER'),
        'adminPassword' => getenv('ORANGEHRM_ADMIN_PASSWORD'),
        'adminEmployeeFirstName' => 'Playground',
        'adminEmployeeLastName' => 'Administrator',
        'workEmail' => 'admin@example.invalid',
        'contactNumber' => null,
        'registrationConsent' => false,
    ],
    'license' => ['agree' => 'y'],
];

umask(0077);
try {
    if (file_put_contents($path, json_encode($config, JSON_THROW_ON_ERROR)) === false) {
        throw new RuntimeException('Could not write the isolated installer configuration.');
    }
    passthru('php /var/www/html/installer/cli_install.php', $status);
} finally {
    if (is_file($path)) {
        unlink($path);
    }
}
exit($status);
