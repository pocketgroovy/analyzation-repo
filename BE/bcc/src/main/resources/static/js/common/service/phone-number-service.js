(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.service('phoneNumberService', function() {

    		this.validateEmergencyContact = function(emergencyContact1, emergencyContact2, emergencyContact3) {
				let emergencyContactIsValid = true;
				if (emergencyContact1 && (!emergencyContact2 || !emergencyContact3)) {
					emergencyContactIsValid = false;
				} else if (emergencyContact2 && (!emergencyContact1 || !emergencyContact3)) {
					emergencyContactIsValid = false;
				} else if (emergencyContact3 && (!emergencyContact1 || !emergencyContact2)) {
					emergencyContactIsValid = false;
				}

				return emergencyContactIsValid;
    		};
    });
})();