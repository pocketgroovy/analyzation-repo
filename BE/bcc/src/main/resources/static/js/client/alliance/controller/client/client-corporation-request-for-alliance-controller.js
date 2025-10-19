/**
 * Created 2020/08/31.
 */
(function () {
	'use strict';
	var app = angular.module('BijinApp');
	app.controller('ClientCorporationRequestForAllianceController',
		['$scope', '$window', 'bootstrapModal', 'errorHandler', 'clientResource', 'corporateAbbreviationValue', 'usageCorporateAbbreviationValue', 'clientSelectPaymentmethod', 'clientUploadIdentification', 'prefectureValueForSelect', 'phoneNumberService','yubinbangoService', 'materialInIndustryValue', 'industryGroupValue', 'inputValidator' ,
			function ($scope, $window, bootstrapModal, errorHandler, clientResource, corporateAbbreviationValue, usageCorporateAbbreviationValue, clientSelectPaymentmethod, clientUploadIdentification, prefectureValueForSelect, phoneNumberService, yubinbangoService, materialInIndustryValue, industryGroupValue, inputValidator) {
				var ctrl = this;

				const TOTAL_NUMBER_OF_INDUSTRY_GROUP = 20;

				ctrl.selectItem = corporateAbbreviationValue;
				ctrl.radioItem = usageCorporateAbbreviationValue;
				ctrl.radioItem2 = clientSelectPaymentmethod;
				ctrl.checkItem = clientUploadIdentification;
				ctrl.emergencyContactIsValid = true;
				ctrl.emergencyContactIsValidPattern = true;
				ctrl.prefectureIsValid = true;
				ctrl.select = {
					corporateAbbreviation: null
				}
				ctrl.materialInIndustryValue = materialInIndustryValue;
				ctrl.industryGroupValue = industryGroupValue;
				ctrl.industryTypeList = [];
				ctrl.industryGroupNameArray = [];
				ctrl.industryTypeNameArray = [];
				ctrl.industryGroup = null;
				ctrl.industryType = null;
				ctrl.materialInIndustry = null;

				ctrl.initClientData = function (client) {
					ctrl.request = client;
					if (client.zip) {
						ctrl.request.zip1 = client.zip.split("-")[0];
						ctrl.request.zip2 = client.zip.split("-")[1];
					}

					if (client.zip1) {
						ctrl.getYubinbango();
					}
					if (client.tel) {
						ctrl.request.tel1 = client.tel.split("-")[0];
						ctrl.request.tel2 = client.tel.split("-")[1];
						ctrl.request.tel3 = client.tel.split("-")[2];
					}
					if (client.emergencyContact) {
						let emergencyContacts = client.emergencyContact.split("-");
						ctrl.request.emergencyContact1 = emergencyContacts[0];
						ctrl.request.emergencyContact2 = emergencyContacts[1];
						ctrl.request.emergencyContact3 = emergencyContacts[2];
					} else {
						ctrl.request.emergencyContact1 = "";
						ctrl.request.emergencyContact2 = "";
						ctrl.request.emergencyContact3 = "";
					}

					for (let i = 0; i < TOTAL_NUMBER_OF_INDUSTRY_GROUP; i++) {
						ctrl.industryGroupNameArray.push({
							key: i + 1,
							value: ctrl.industryGroupValue[i].industryGroupName
						})
					}

					if (ctrl.client.industryGroup) {
						ctrl.industryTypeNameArray = ctrl.industryGroupValue[ctrl.client.industryGroup - 1].hasIndustryType;
					}

					ctrl.industryGroup = ctrl.industryGroupNameArray[ctrl.client.industryGroup - 1];

					if (ctrl.client.industryType) {
						ctrl.industryType = ctrl.industryGroupValue[ctrl.client.industryGroup - 1].hasIndustryType.filter(e => e.id === ctrl.client.industryType)[0];
					} else {
						ctrl.industryType = null;
					}

					if (ctrl.client.materialInIndustry) {
						ctrl.materialInIndustry = ctrl.materialInIndustryValue[ctrl.client.materialInIndustry - 1];
					} else {
						ctrl.materialInIndustry = null;
					}
				}

				ctrl.prefectureIds = prefectureValueForSelect;
				ctrl.prefectureId = "";

				ctrl.initPrefectureValue = function () {
					if (!ctrl.client.prefectureId) {
						ctrl.client.prefectureId = 0;
					}
					ctrl.prefectureId = ctrl.prefectureIds[ctrl.client.prefectureId];
					ctrl.checkPrefecture();
				}

				ctrl.request = {
					usageCorporateAbbreviation : 0
				};
				ctrl.noImageFlg = false;

				// 法人略語あり:NGメールドメイン
				const CONST_NOU_USED_DOMAINS = /@(gmail.com|yahoo.co.jp|icloud.com|i.softbank.jp|ezweb.ne.jp|docomo.ne.jp|nifty.com|hotmail.co.jp|hotmail.com)\s*$/;

                ctrl.init = function () {
					ctrl.request.allianceIndificationCodeFlg = ctrl.allianceCustom.identificationCodeFlg;
                }

				ctrl.selectInit = function () {
					for (var i = 0; i < ctrl.selectItem.length; i++) {
						if (ctrl.selectItem[i].value == ctrl.client.corporateAbbreviation) {
							ctrl.select.corporateAbbreviation = ctrl.selectItem[i];
						}
					}
				}


				ctrl.validateAddress1 = function () {
					var inputValue = ctrl.request.address1;
					ctrl.invalidCharacter1 =  inputValidator.checkConstainMachineDependentCharater(inputValue);

				}

				ctrl.validateAddress2 = function () {
					var inputValue = ctrl.request.address2;
					ctrl.invalidCharacter2 =  inputValidator.checkConstainMachineDependentCharater(inputValue);

				}
				ctrl.initImageCheck = function () {
					if (ctrl.request.identification1 != null && ctrl.request.identification2 != null && ctrl.request.identification3 != null && ctrl.request.identification4 != null) {
						ctrl.request.userIdentification = [false, false, true];
					} else if (ctrl.request.identification1 != null && ctrl.request.identification2 != null) {
						ctrl.request.userIdentification = [false, true, false];
					} else {
						ctrl.request.userIdentification = [true, false, false];
					}
				}

				ctrl.requestInitSettlement = function () {
					if (ctrl.request.paymentType == 1 && ctrl.request.accountType == 1) {
						ctrl.request.settlementMethod = "カード決済";
					} else {
						ctrl.request.settlementMethod = "請求書発行";
					}
				}

				ctrl.inputSettlement = function (value) {
					ctrl.request.settlementMethod = value;
				}

				//ラジオボタン用チェックを入れるべきか判定 
				ctrl.isMatch = function (checkValue, key) {
					return angular.equals(checkValue, key);
				}

	            /**
	             * 電話・郵便番号をセパレート
	             */
				ctrl.initTemp = function (client) {
					if (client) {
						var separatedZip = client.zip.split('-');
						var separatedTel = client.tel.split('-');
						ctrl.tmp = {
							zip1: separatedZip[0],
							zip2: separatedZip[1],
							tel1: separatedTel[0],
							tel2: separatedTel[1],
							tel3: separatedTel[2]
						};
					} else {
						ctrl.tmp = {
							zip1: null,
							zip2: null,
							tel1: null,
							tel2: null,
							tel3: null
						}
					}
				}

				ctrl.checkChenge = function (key) {
					if (key == 0) {
						ctrl.request.userIdentification[0] = true;
						ctrl.request.userIdentification[1] = false;
						ctrl.request.userIdentification[2] = false;
					} else if (key == 1) {
						ctrl.request.userIdentification[0] = false;
						ctrl.request.userIdentification[1] = true;
						ctrl.request.userIdentification[2] = false;
					} else {
						ctrl.request.userIdentification[0] = false;
						ctrl.request.userIdentification[1] = false;
						ctrl.request.userIdentification[2] = true;
					}
				}

				// メールアドレス
				$scope.$watch('ctrl.client.email', function () {
					ctrl.validationSettlement();
				});

				// 法人略語
				$scope.$watch('ctrl.request.usageCorporateAbbreviation', function () {
					ctrl.validationSettlement();
				});

				// 決済方法
				$scope.$watch('ctrl.request.settlementMethod', function () {
					ctrl.validationSettlement();
				});

				// 決済方法チェック (法人略語あり & フリーアドレス & 請求書発行)
				ctrl.validationSettlement = function () {
					ctrl.invalidSettlement = ((ctrl.request.usageCorporateAbbreviation == "1" || ctrl.request.usageCorporateAbbreviation == "2")
						&& CONST_NOU_USED_DOMAINS.test(ctrl.client.email)
						&& ctrl.request.settlementMethod === "請求書発行");
				}

				ctrl.changeIndustryTypeList = function (industryGroup) {
					if (industryGroup) {
						ctrl.industryTypeNameArray = ctrl.industryGroupValue[industryGroup.key - 1].hasIndustryType;
					} else {
						ctrl.industryTypeNameArray = [];
						ctrl.industryType = null;
					}
					return ctrl.industryTypeNameArray;
				}

				ctrl.accountInfoRequest = function (validate, request) {
					let emergencyContactIsValid = ctrl.emergencyContactIsValidPattern && ctrl.emergencyContactIsValid;

					if (validate || (request.usageCorporateAbbreviation != 0 && ctrl.select.corporateAbbreviation == null) || ctrl.invalidSettlement || !emergencyContactIsValid || !ctrl.prefectureIsValid || ctrl.invalidCharacter1 || ctrl.invalidCharacter2) {
						bootstrapModal.alert('入力内容を確認してください');
						return false;
					}

					ctrl.request.allianceIndificationCodeFlg = ctrl.allianceCustom.identificationCodeFlg;

					// 電話番号を戻す
					ctrl.request.tel = ctrl.request.tel1 + '-' + ctrl.request.tel2 + '-' + ctrl.request.tel3;

					// 郵便番号を戻す
					ctrl.request.zip = ctrl.request.zip1 + '-' + ctrl.request.zip2;

					if (ctrl.select.corporateAbbreviation != null) {
						request.corporateAbbreviation = ctrl.select.corporateAbbreviation.value;
					}
					if (document.getElementById("clientImgArea1") != null) {
						if (document.getElementById("clientImgArea1").getElementsByClassName("dropzoneImageThumb")[0] == undefined) {
							ctrl.request.identification1 = "delete";
						}
					} else {
						ctrl.request.identification1 = "delete";
					}
					if (document.getElementById("clientImgArea2") != null) {
						if (document.getElementById("clientImgArea2").getElementsByClassName("dropzoneImageThumb")[0] == undefined) {
							ctrl.request.identification2 = "delete";
						}
					} else {
						ctrl.request.identification2 = "delete";
					}
					if (document.getElementById("clientImgArea3") != null) {
						if (document.getElementById("clientImgArea3").getElementsByClassName("dropzoneImageThumb")[0] == undefined) {
							ctrl.request.identification3 = "delete";
						}
					} else {
						ctrl.request.identification3 = "delete";
					}
					if (document.getElementById("clientImgArea4") != null) {
						if (document.getElementById("clientImgArea4").getElementsByClassName("dropzoneImageThumb")[0] == undefined) {
							ctrl.request.identification4 = "delete";
						}
					} else {
						ctrl.request.identification4 = "delete";
					}

					// iconの削除
					if (document.getElementById('client_icon') == null) {
						ctrl.request.icon = "delete";
					} else {
						if (document.getElementById("client_icon").getElementsByClassName("dropzoneImageThumbDeleteButton")[0] == undefined) {
							ctrl.request.icon = "delete";
						}
					}

					// 決済方法チェック
					switch(ctrl.allianceCustom.billingType){
						case 0:
							request.settlementMethod = "請求書発行";
							break;
						case 1:
							request.settlementMethod = "カード決済";
							break;
						case 2:
							if(ctrl.request.usageCorporateAbbreviation == 0) request.settlementMethod = "カード決済";
							break;
					}

					request.prefectureValue = ctrl.prefectureId;
					request.emergencyContact = ctrl.request.emergencyContact1.trim() ? ctrl.request.emergencyContact1 + '-' + ctrl.request.emergencyContact2 + '-' + ctrl.request.emergencyContact3 : null;
					if (request.industryGroup !== ctrl.industryGroup.key) {
						request.industryGroup = ctrl.industryGroup.value;
					} else {
						request.industryGroup = null;
					}

					if (request.industryType !== ctrl.industryType.id) {
						request.industryType = ctrl.industryType.name;
					} else {
						request.industryType = null;
					}

					if (ctrl.materialInIndustry === undefined) {
						ctrl.materialInIndustry = null;
					}

					if (ctrl.materialInIndustry) {
						if (request.materialInIndustry !== ctrl.materialInIndustry.key) {
							request.materialInIndustry = ctrl.materialInIndustry.value;
						} else {
							request.materialInIndustry = null;
						}
					} else {
						if (request.materialInIndustry !== ctrl.materialInIndustry) {
							request.materialInIndustry = "";
						} else {
							request.materialInIndustry = null;
						}
					}

					clientResource.request(request, function (data) {
						bootstrapModal.alert('企業情報変更を申請しました').result.then(function () {
							$window.location.reload();
						});
					}, function (err) {
						errorHandler.handle(err);
						console.log(err);
					});
				}

				ctrl.validateEmergencyContact = function () {
					ctrl.emergencyContactIsValid = phoneNumberService.validateEmergencyContact(ctrl.request.emergencyContact1, ctrl.request.emergencyContact2, ctrl.request.emergencyContact3);
					ctrl.emergencyContactIsValidPattern = (ctrl.isNumber(ctrl.request.emergencyContact1) && ctrl.isNumber(ctrl.request.emergencyContact2) && ctrl.isNumber(ctrl.request.emergencyContact3));
				}

				ctrl.isNumber = function(phoneNumber) {
					if (!phoneNumber) {
						return true;
					}
					let urlRegex = new RegExp("^[0-9]+$");
					return urlRegex.test(phoneNumber);

				}

				ctrl.checkPrefecture = function () {
					ctrl.prefectureIsValid = ctrl.prefectureId !== "-- 選択してください --";
				}

				// Displays the retrieved address values 
				ctrl.getAddressFromzipcode = function () {
					// get address data 
					var addressList = Object.entries(yubin).find(e => e[0] == ctrl.client.zip1 + ctrl.client.zip2);
					var address1 = "";
					var address2 = "";
					if (addressList) {
						// display data processing 
						address1 += addressList[1][1] ? addressList[1][1] : "";

						address1 += addressList[1][2] ? addressList[1][2] : "";
						address2 += addressList[1][3] ? addressList[1][3] : "";

						// zone location assignment
						let textSelect = yubinbangoService.area[addressList[1][0]];
						ctrl.prefectureId = textSelect;
						ctrl.checkPrefecture();
					}
					ctrl.request.address1 = address1;
					ctrl.request.address2 = address2;
				}

				// Get file address and assign data
				ctrl.getYubinbango = function () {
					if (ctrl.client.zip1) {
						yubinbangoService.addScriptyYubinbango(ctrl.client.zip1);
					}
				}

			}
		]);
})();
