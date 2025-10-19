/**
 * Created 2020/08/31.
 */
(function () {
	'use strict';
	var app = angular.module('BijinApp');
	app.controller('ClientEditForAllianceController',
		['prefectureValueForSelect', 'materialInIndustryValue', 'industryGroupValue', function (prefectureValueForSelect, materialInIndustryValue, industryGroupValue) {
			var ctrl = this;

			ctrl.materialInIndustryValue = materialInIndustryValue;
			ctrl.industryGroupValue = industryGroupValue;

			ctrl.init = function(client, allianceCustom) {
				ctrl.allianceCustom = allianceCustom;
				ctrl.client = client;
				if (ctrl.client != null) {
					if (ctrl.client.icon != null) {
						ctrl.client.icon = ctrl.client.icon + "?v=" + Math.floor((Math.random() * 100) + 1);
					}
					if (ctrl.client.identification1 != null) {
						ctrl.client.identification1 = ctrl.client.identification1 + "?v=" + Math.floor((Math.random() * 100) + 1);
					}
					if (ctrl.client.identification2 != null) {
						ctrl.client.identification2 = ctrl.client.identification2 + "?v=" + Math.floor((Math.random() * 100) + 1);
					}
					if (ctrl.client.identification3 != null) {
						ctrl.client.identification3 = ctrl.client.identification3 + "?v=" + Math.floor((Math.random() * 100) + 1);
					}
					if (ctrl.client.identification4 != null) {
						ctrl.client.identification4 = ctrl.client.identification4 + "?v=" + Math.floor((Math.random() * 100) + 1);
					}
					if (ctrl.client.industryGroup && ctrl.client.industryType) {
						ctrl.industryType = ctrl.industryGroupValue[ctrl.client.industryGroup - 1].hasIndustryType.filter(e => e.id === ctrl.client.industryType)[0].name;
						ctrl.industryGroup = ctrl.industryGroupValue[ctrl.client.industryGroup - 1].industryGroupName;
					}
					if (ctrl.client.materialInIndustry) {
						ctrl.materialInIndustry = ctrl.materialInIndustryValue[ctrl.client.materialInIndustry - 1].value;
					}
				}
			}
			ctrl.prefectureValue = prefectureValueForSelect;
			/**
			 * 電話・郵便番号をセパレート
			 */
			ctrl.initTemp = function (client) {

				var separatedZip = client.zip.split('-');
				var separatedTel = client.tel.split('-');
				ctrl.separatedEmergencyContact = client.emergencyContact != null ? client.emergencyContact.split('-') : null;
				ctrl.tmp = {
					zip1: separatedZip[0],
					zip2: separatedZip[1],
					tel1: separatedTel[0],
					tel2: separatedTel[1],
					tel3: separatedTel[2]
				};
			}

		}
		]);
})();
