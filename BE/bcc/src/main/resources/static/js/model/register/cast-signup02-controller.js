(function() {
	'use strict';
	var app = angular.module('BijinApp');
	app.controller('CastSignUp02Controller', [ '$scope', "$http", "$window", '$q', 'profileRegist02Resource', 'errorHandler', 'prefectureGroupValue', 'birthplaceValue', 'yubinbangoService', 'inputValidator' ,
			function($scope, $http, $window, $q, profileRegist02Resource, errorHandler, prefectureGroupValue, birthplaceValue, yubinbangoService, inputValidator) {
				var ctrl = this;
				ctrl.prefectureGroupValue = prefectureGroupValue;
				ctrl.birthplaceValue = birthplaceValue;
				ctrl.cast;
				ctrl.invalid = false;

				//生年月日用のプルダウンの値
				var time = new Date();
				var year = time.getFullYear();
				ctrl.year = [];
				ctrl.month = [];
				ctrl.day = [];
				ctrl.NowYear = year;

				const WITHLAB_SYSID = 171;
				const COCRECO_SYSID = 384;

				ctrl.init = function (cast, sysId){
					ctrl.cast = cast;
					if(sysId){
						ctrl.cast.sysId = sysId;
						let birthday = null;
						if (sysId === WITHLAB_SYSID) {
							birthday = new Date(new Date(ctrl.cast.birthdate).toLocaleString("ja-JP", {timeZone: "Asia/Tokyo"}));
						} else if (sysId === COCRECO_SYSID) {
							birthday = new Date(new Date().toLocaleString("ja-JP", {timeZone: "Asia/Tokyo"}));
						}
						
						ctrl.defaultYear = birthday.getFullYear();
						ctrl.defaultMonth = birthday.getMonth() + 1;
						ctrl.defaultDay = birthday.getDate();
						if(ctrl.cast.zip){
							if(ctrl.cast.zip.indexOf('-') < 0) {
								ctrl.zip1 = ctrl.cast.zip.substr(0,3);
								ctrl.zip2 = ctrl.cast.zip.substr(3,4);
							} else {
								var zip = ctrl.cast.zip.split('-');
								ctrl.zip1 = (zip && zip[0]) ? zip[0] : '';
								ctrl.zip2 = (zip && zip[1]) ? zip[1] : '';
							}
							if (ctrl.zip1) {
								ctrl.getYubinbango();
							}

						}

						ctrl.currentPrefectureId = ctrl.cast.currentPrefecturesId
						// ctrl.
					}else {
						ctrl.defaultYear = ctrl.year[0];
						ctrl.defaultMonth = ctrl.month[0];
						ctrl.defaultDay = ctrl.day[0];
						ctrl.currentPrefectureId = ctrl.prefectureGroupValue[0].key;
					}

				}



				for(var y = year; y >= 1900; y--){
					ctrl.year.push(y);
				}
				for(var m = 1; m <= 12; m++){
					ctrl.month.push(m);
				}
				for(var d = 1; d <= 31; d++){
					ctrl.day.push(d);
				}

				//性別の項目にクリックされたときの処理
				ctrl.inputGender = function (value) {
					ctrl.cast.gender = value;
				}

				//ラジオボタン用チェックを入れるべきか判定
				ctrl.isMatch = function(checkValue, key){
					return angular.equals(checkValue, key)
				}

				//生成時に
				ctrl.birthCheck = function(date,datetype){
					var birth = new Date(date);
					if(datetype == 'year'){
						ctrl.birthYear = birth.getFullYear();
					}else if(datetype == 'month'){
						ctrl.birthMonth = birth.getMonth()+1;
					}else if(datetype == 'day'){
						ctrl.birthDay = birth.getDate();
					}
				}

				function calculateAge(birthday) {
					var birth = birthday.split('-');
					var today = new Date();
					if ( parseInt(birth[1], 10) * 100 + parseInt(birth[2], 10) > (today.getMonth() + 1) * 100 + today.getDate() ) {
						return today.getFullYear() - parseInt(birth[0], 10) - 1;
					}
					return today.getFullYear() - parseInt(birth[0], 10);
				}

				//親権者情報表示判定
				ctrl.minority = true;
				ctrl.validate = true;
				$scope.$watchGroup(["ctrl.birthYear", "ctrl.birthMonth", "ctrl.birthDay"], function(){
					if(ctrl.birthYear && ctrl.birthMonth && ctrl.birthDay){
						ctrl.cast.birthdate = ctrl.birthYear + "-" + ctrl.birthMonth + "-" + ctrl.birthDay,"yyyy-mm-dd";
						if(calculateAge(ctrl.cast.birthdate) >= 20){
							ctrl.minority = false;
							ctrl.validate = false;
						}else {
							ctrl.minority = true;
							ctrl.validate = true;
						}
					}else {
						ctrl.minority = true;
						ctrl.validate = true;
					}
				});

				//親権者情報入力判定
				$scope.$watchGroup(["ctrl.cast.subProfile.protectorName", "ctrl.cast.subProfile.protectorAddress", "ctrl.cast.subProfile.protectorTel"], function(){
					if(ctrl.protectorName && ctrl.protectorAddress && ctrl.protectorTel){
						ctrl.validate = false;
					}else {
						ctrl.validate = true;
					}
				});

				ctrl.inputProfile = function(){
					ctrl.profileInput = true;
				}

				ctrl.backProfile = function(){
					ctrl.profileInput = false;
				}

				ctrl.checkDate = function (birthdatestr) {
					var today = new Date();
					let birthdate = new Date(birthdatestr);
					var futureDate = new Date(birthdate.getFullYear() + 20, birthdate.getMonth(), birthdate.getDate());
					if (today > futureDate) {
						return true;
					} else {
						return false;
					}
				}

				// 保存
				ctrl.save = function(invalid, cast) {
					console.log(invalid);
					ctrl.validAddr = ctrl.validateAddress(cast.address1) || ctrl.validateAddress(cast.address2);
					if (invalid || ctrl.validAddr) {
						ctrl.invalid = true;
					} else {

						//郵便番号を結合して格納
						if(ctrl.zip1 != null && ctrl.zip2 != null){
							cast.zip = ctrl.zip1 + "-" + ctrl.zip2;
						}

						//生年月日の値を格納
						if(ctrl.birthYear != null && ctrl.birthMonth != null && ctrl.birthDay != null){
							var birthMonthStr = ctrl.birthMonth < 10 ? "0" + ctrl.birthMonth : ctrl.birthMonth;
							var birthDayStr = ctrl.birthDay < 10 ? "0" + ctrl.birthDay : ctrl.birthDay;
							cast.birthdate = ctrl.birthYear + "-" + birthMonthStr + "-" + birthDayStr;
						}

						if(!ctrl.checkDate(cast.birthdate) && (cast.subProfileForm ?  ctrl.validateAddress(cast.subProfileForm.protectorAddress) : false )){
							ctrl.invalid = true;
							ctrl.validAddr = true;
							return;
						}

						profileRegist02Resource.regist({id: cast.id, cast: cast, sysId: cast.sysId},function (data) {
							var url = '/cast/public/profile/register/03/' + cast.id;
							if(cast.sysId){
								url += '?sys_id=' + cast.sysId;
							}
							$window.location.href = url ;
						}, function (err) {
							errorHandler.castUiHandle(err);
							console.log(err);
						});
					}
				}
				ctrl.validateAddress = function (value) {
					if(inputValidator.checkConstainMachineDependentCharater(value)){
						return  true;
					}
					return false;
				}
				// Displays the retrieved address values
				ctrl.getAddressFromzipcode = function () {
					var addressList = Object.entries(yubin).find(e => e[0] == ctrl.zip1 + ctrl.zip2);
					var address1 = "";
					var address2 = "";
					if (addressList) {
						// display data processing 
						address1 += addressList[1][1] ? addressList[1][1] : "";

						address1 += addressList[1][2] ? addressList[1][2] : "";
						address2 += addressList[1][3] ? addressList[1][3] : "";

						// zone location assignment 
						ctrl.cast.currentPrefectureId = parseInt(addressList[1][0]);
					}
					ctrl.cast.address1 = address1;
					ctrl.cast.address2 = address2;
					ctrl.validateAddress(ctrl.cast.address1)
					ctrl.validateAddress(ctrl.cast.address2)
				}

				// Get file address and assign data
				ctrl.getYubinbango = function () {
					if (ctrl.zip1) {
						yubinbangoService.addScriptyYubinbango(ctrl.zip1);
					}
				}
	}]);
})();
