<?php
require_once(__DIR__ . '/cloudcrasher.php');

$loopCount = empty($argv[1]) ? 1 : intval($argv[1]);
$maxLength = empty($argv[2]) ? 10 : intval($argv[2]);

$jvmKiller = new Cloudcrasher('59.106.213.38');
$jvmKiller->login('model', 'maekawakenichi+5@gmail.com', '95gks5hl');
$jvmKiller->executeLoadTest('uploaded/job/16/mainImg.jpg', 'image/jpeg;charset=UTF-8', 'GET', null, $loopCount, $maxLength);
