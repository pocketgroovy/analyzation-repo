(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('AppointmentNumberValue',
                {
                   0 : "--",
                   1 : "1回以上",
                   3 : "3回以上",
                   5 : "5回以上",
									 10 : "10回以上"
	                });
})();
