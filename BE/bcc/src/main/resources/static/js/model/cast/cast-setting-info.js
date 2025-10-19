(function(){
	'use strict';
	var app = angular.module('BijinApp');
	app.controller('CastSettingInfoController',["$scope", "$http", "$window", "$modal", "errorHandler", "occupationValue", "prefectureGroupValue", "profileResource", "birthplaceValue", 'yubinbangoService', 'inputValidator' ,
		function($scope, $http, $window, $modal, errorHandler, occupationValue, prefectureGroupValue, profileResource, birthplaceValue, yubinbangoService, inputValidator){
			var ctrl = this;
			ctrl.occupationValue = occupationValue;
			ctrl.prefectureGroupValue = prefectureGroupValue;
			ctrl.birthplaceValue = birthplaceValue;
			ctrl.cast;
			var selectNoneText = {key: 0, value: "-- 選択してください --"};

			ctrl.initCurrentPrefecture = function () {
				if (ctrl.cast.currentPrefecturesId === 0) {
					let updateItem = ctrl.prefectureGroupValue.find(item => item.key === 0);
					if (updateItem) {
						updateItem.value = selectNoneText.value;
					}
				}
				if (!ctrl.cast.currentPrefecturesId) {
					ctrl.prefectureGroupValue.unshift(selectNoneText);
					ctrl.cast.currentPrefecturesId = 0;
				}
			};

			ctrl.selectPrefecture = function () {
				if (ctrl.cast.currentPrefecturesId !== selectNoneText.key && ctrl.prefectureGroupValue.includes(selectNoneText)) {
					ctrl.prefectureGroupValue.splice(0, 1);
				}
			};

			ctrl.initBirthPlace = function () {
				if (ctrl.cast.prefectureId === 0) {
					let updateItem = ctrl.birthplaceValue.find(item => item.key === 0);
					if (updateItem) {
						updateItem.value = selectNoneText.value;
					}
				}
				if (!ctrl.cast.prefectureId) {
					ctrl.birthplaceValue.unshift(selectNoneText);
					ctrl.cast.prefectureId = 0;
				}
			};

			ctrl.selectbirthPlace = function () {
				if (ctrl.cast.prefectureId !== selectNoneText.key && ctrl.birthplaceValue.includes(selectNoneText)) {
					ctrl.birthplaceValue.splice(0, 1);
				}
			};

			//性別の項目にクリックされたときの処理
			ctrl.inputGender = function (value) {
				ctrl.cast.gender = value;
			}

			//郵便番号を分割して表示
			ctrl.separateZip = function(zip){
				if (zip) {
					var zipArray = zip.split('-');
					ctrl.zip1 = zipArray[0];
					ctrl.zip2 = zipArray[1];
				}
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

			//生年月日用のプルダウンの値
			var time = new Date();
			var year = time.getFullYear();
			ctrl.year = [];
			ctrl.month = [];
			ctrl.day = [];
			ctrl.NowYear = year;

			for(var y = year; y >= 1900; y--){
				ctrl.year.push(y);
			}
			for(var m = 1; m <= 12; m++){
				ctrl.month.push(m);
			}
			for(var d = 1; d <= 31; d++){
				ctrl.day.push(d);
			}

			function calculateAge(birthday) {
				var birth = birthday.split('-');
				var today = new Date();
				if ( parseInt(birth[1], 10) * 100 + parseInt(birth[2], 10) > (today.getMonth() + 1) * 100 + today.getDate() ) {
					return today.getFullYear() - parseInt(birth[0], 10) - 1;
				}
				return today.getFullYear() - parseInt(birth[0], 10);
			}

			ctrl.minority = false;
			$scope.$watchGroup(["ctrl.birthYear", "ctrl.birthMonth", "ctrl.birthDay"], function(){
				if(ctrl.birthYear && ctrl.birthMonth && ctrl.birthDay){
					ctrl.cast.birthdate = ctrl.birthYear + "-" + (ctrl.birthMonth < 10 ? ("0" + ctrl.birthMonth) : ctrl.birthMonth) + "-" + (ctrl.birthDay < 10 ? ("0" + ctrl.birthDay) : ctrl.birthDay),"yyyy-mm-dd";
					if(calculateAge(ctrl.cast.birthdate) >= 20){
						ctrl.minority = false;
					}else {
						ctrl.minority = true;
					}
				}else {
					ctrl.minority = true;
				}
			});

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
			ctrl.save = function(invalid, form, cast) {

				ctrl.validAddr = ctrl.validateAddress(cast.address1) ||
					ctrl.validateAddress(cast.address2) || !cast.gender || cast.prefectureId === selectNoneText.key || cast.currentPrefecturesId === selectNoneText.key;

				// 入力エラーがある場合はエラーモーダル表示
				if (invalid || ctrl.validAddr) {
					form.invalidCharacter1 = ctrl.validateAddress(cast.address1) || ctrl.validateAddress(cast.address2);
					form.gender = !cast.gender;
					form.birthPlace = cast.prefectureId === selectNoneText.key;
					form.prefecture = cast.currentPrefecturesId === selectNoneText.key;
					ctrl.openAlertModal(form);
				} else {
					form.invalidCharacter1 = false;
					//郵便番号を結合して格納
					if(ctrl.zip1 != null && ctrl.zip2 != null){
						cast.zip = ctrl.zip1 + "-" + ctrl.zip2;
					}

					//生年月日の値を格納
					cast.birthdate = ctrl.birthYear + "-" + (ctrl.birthMonth < 10 ? ("0" + ctrl.birthMonth) : ctrl.birthMonth) + "-" + (ctrl.birthDay < 10 ? ("0" + ctrl.birthDay) : ctrl.birthDay),"yyyy-mm-dd";

					if(!ctrl.checkDate(cast.birthdate) && (cast.subProfileForm ?  ctrl.validateAddress(cast.subProfileForm.protectorAddress) : false )){
						form.invalidCharacter1 = true;
						ctrl.openAlertModal(form);
						return;
					}
					cast.subProfileForm = cast.subProfile;
					profileResource.save(cast,function (data) {
						ctrl.openModal();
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
			//画面遷移用
			ctrl.changePage = function (path) {
				$window.location.pathname = path;
			};

			// 入力エラーモーダルを開く
			ctrl.openAlertModal = function (form) {
				$modal.open({
					templateUrl: 'cast_setting_alert_modal',
					controller: 'CastSettingAlertModalController as ctrl',
					size: 'lg',
					resolve: {
						form : function() {
							return form;
						}
					}
				});
			};

			// モーダル
			ctrl.openModal = function () {
				$modal.open({
					templateUrl: 'cast_modal',
					controller: 'CastModalController as ctrl',
					size: 'lg',
					resolve: {
						title: function() {
							return angular.copy(null);
						},
						text : function() {
							return angular.copy('基本情報を更新しました。');
						},
						button : function() {
							return angular.copy('閉じる');
						},
						isLogin : function() {
							return angular.copy(false);
						},
						isReload : function() {
							return angular.copy(false);
						},
						sysId : function (){
							return angular.copy(null)
						}
					}
				});
			};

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
					ctrl.cast.currentPrefecturesId = addressList[1][0];
				}
				ctrl.cast.address1 = address1;
				ctrl.cast.address2 = address2;

				document.getElementsByName('address1')[0].value = address1;
				document.getElementsByName('address2')[0].value = address2;
			}

			// Get file address and assign data
			ctrl.getYubinbango = function () {
				if (ctrl.zip1) {
					yubinbangoService.addScriptyYubinbango(ctrl.zip1);
				}
			}

		}]);
})();
