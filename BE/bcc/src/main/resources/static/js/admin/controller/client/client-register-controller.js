(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('ClientRegisterController',
        ['$scope', '$modalInstance', 'clientResource', 'errorHandler', '$timeout', 'bootstrapModal', '$window', 'prefectureValue', 'client','corporateAbbreviationValue','clientUploadIdentification','usageCorporateAbbreviationValue', 'materialInIndustryValue', 'industryGroupValue', 'checkAllianceIndificationCodeResource',
        function($scope, $modalInstance, clientResource, errorHandler, $timeout, bootstrapModal, $window, prefectureValue, client, corporateAbbreviationValue,clientUploadIdentification, usageCorporateAbbreviationValue, materialInIndustryValue, industryGroupValue, checkAllianceIndificationCodeResource) {
            var ctrl = this;

            ctrl.accountType = {
                0: "その他",
                1: "従量",
                2: "定額"
            }
            ctrl.paymentType = {
                0: "その他",
                1: "カード決済",
                2: "手動"
            }
            ctrl.select = {
                corporateAbbreviation:null
            }

            const TOTAL_NUMBER_OF_INDUSTRY_GROUP = 20;
            ctrl.materialInIndustryValue = materialInIndustryValue;
            ctrl.industryGroupValue = industryGroupValue;
            ctrl.industryTypeIsValid = true;
            ctrl.industryTypeList = [];
            ctrl.industryGroupNameArray = [];
            ctrl.industryTypeNameArray = [];
            ctrl.industryGroup = null;
            ctrl.industryType = null;
            ctrl.materialInIndustry = null;

            //client-detail-controllerから受け渡し
            ctrl.client = client.client;
            ctrl.client.allianceIndificationCodeTmp = ctrl.client.allianceIndificationCode;
            //clear cache in cloudfront when change image
            if (ctrl.client != null) {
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

                for (let i = 0; i < TOTAL_NUMBER_OF_INDUSTRY_GROUP; i++) {
                    ctrl.industryGroupNameArray.push({
                        key: i + 1,
                        value: ctrl.industryGroupValue[i].industryGroupName
                    })
                }

                if (ctrl.client.industryGroup) {
                    ctrl.industryTypeNameArray = ctrl.industryGroupValue[ctrl.client.industryGroup - 1].hasIndustryType;
                }
            }

            ctrl.selectItem = corporateAbbreviationValue;
            ctrl.radioItem = usageCorporateAbbreviationValue;
            ctrl.checkItem = clientUploadIdentification;
            var agencyArr = client.agency;
            ctrl.agency = {null: "なし"};
            for(var i = 0; i < agencyArr.length; i++){
                ctrl.agency[agencyArr[i][0]] = agencyArr[i][1];
            }

            ctrl.paymentMethod = {
                0: "カード決済",
                1: "請求書決済",
                2: "請求対象外"
            };
            var paymentMap = {
                "1-1": 0,
                "0-2": 1,
                "0-0": 2
            };
            var paymentKey = ctrl.client.accountType + "-" + ctrl.client.paymentType;
            ctrl.paymentMethodIndex = paymentMap[paymentKey];

            ctrl.initIndustryGroupValue = function () {
                if (ctrl.client.industryGroup) {
                    ctrl.industryGroup = ctrl.industryGroupNameArray[ctrl.client.industryGroup - 1];
                }
            }

            ctrl.initIndustryTypeValue = function () {
                if (ctrl.client.industryType) {
                    ctrl.industryType = ctrl.industryGroupValue[ctrl.client.industryGroup - 1].hasIndustryType.filter(e => e.id === ctrl.client.industryType)[0];
                } else {
                    ctrl.industryType = null;
                }
            }

            ctrl.initMaterialInIndustryValue = function () {
                if (ctrl.client.materialInIndustry) {
                    ctrl.materialInIndustry = ctrl.materialInIndustryValue[ctrl.client.materialInIndustry - 1];
                }
            }

            ctrl.changeIndustryTypeList = function (industryGroup) {
                if (industryGroup) {
                    ctrl.industryTypeNameArray = ctrl.industryGroupValue[industryGroup.key - 1].hasIndustryType;
                } else {
                    ctrl.industryTypeNameArray = [];
                }
                ctrl.client.industryType = null;
                return ctrl.industryTypeNameArray;
            }

            ctrl.selectInit = function(){
            	for(var i = 0;i < ctrl.selectItem.length;i++){
            		if(ctrl.selectItem[i].value == ctrl.client.corporateAbbreviation){
            			ctrl.select.corporateAbbreviation = ctrl.selectItem[i];
            		}
            	}
            }

            ctrl.changeValue = function (key) {
                checkAllianceIndificationCodeResource.checkExist(
                    {
                        userId: ctrl.client.id,
                        allianceIndificationcode: key ? key : ""
                    },
                    function (data) {
                        if (data.result === true) {
                            ctrl.checkExist = true;
                        } else {
                            ctrl.checkExist = false;
                        }
                    }, function (err) {
                        console.log(err);
                    });

                ctrl.isAllianceIndificationCodeNull = key ? false : true;
            }

            $scope.$watch('ctrl.client.email', function(newValue, oldValue) {
                if(angular.equals(newValue, oldValue)) {
                    ctrl.paramCheck = 'ng';
                } else {
                    ctrl.paramCheck = 'ok';
                }
            });

            if(ctrl.client != null) {
                ctrl.client.prefectureId = String(ctrl.client.prefectureId);
            }
            
            ctrl.initImageCheck = function(){
            	if(ctrl.client.identification1 != null && ctrl.client.identification2 != null && ctrl.client.identification3 != null && ctrl.client.identification4 != null){
            		ctrl.client.userIdentification = [false,false,true];
            	}else if(ctrl.client.identification1 != null && ctrl.client.identification2 != null){
            		ctrl.client.userIdentification = [false,true,false];
            		if(ctrl.client.identification1 != null){
            			ctrl.firstImage = true;
            		}else{
            			ctrl.firstImage = false;
            		}
            	}else{
            		ctrl.client.userIdentification = [true,false,false];
            	}
            }
            
            ctrl.checkChenge = function(key){
            	if(key==0){
            		ctrl.client.userIdentification[0] = true;
            		ctrl.client.userIdentification[1] = false;
            		ctrl.client.userIdentification[2] = false;
            	}else if(key==1){
            		ctrl.client.userIdentification[0] = false;
            		ctrl.client.userIdentification[1] = true;
            		ctrl.client.userIdentification[2] = false;
            	}else{
            		ctrl.client.userIdentification[0] = false;
            		ctrl.client.userIdentification[1] = false;
            		ctrl.client.userIdentification[2] = true;
            	}
            }

            ctrl.prefecture = prefectureValue;
            ctrl.setPaymentMethod = function() {
                switch (ctrl.paymentMethodIndex) {
                    case "0":
                        ctrl.client.accountType = 1;
                        ctrl.client.paymentType = 1;
                        break;
                    case "1":
                        ctrl.client.accountType = 0;
                        ctrl.client.paymentType = 2;
                        break;
                    case "2":
                        ctrl.client.accountType = 0;
                        ctrl.client.paymentType = 0;
                        break;
                }
            };
            // 保存
            ctrl.save = function() {

                ctrl.client.industryGroup = ctrl.industryGroup.key;
                ctrl.client.industryType = ctrl.industryType.id;
                if (ctrl.materialInIndustry) {
                    ctrl.client.materialInIndustry = ctrl.materialInIndustry.key;
                }

            	if(ctrl.select.corporateAbbreviation != null){
            		ctrl.client.corporateAbbreviation = ctrl.select.corporateAbbreviation.value;
            	}
            	if(document.getElementById("clientImgArea1") != null){
                	if(document.getElementById("clientImgArea1").getElementsByClassName("dropzoneImageThumb")[0] == undefined){
                		ctrl.client.identification1 = "delete";
                	}
            	}else{
            		ctrl.client.identification1 = "delete";
            	}
            	if(document.getElementById("clientImgArea2") != null){
                	if(document.getElementById("clientImgArea2").getElementsByClassName("dropzoneImageThumb")[0] == undefined){
                		ctrl.client.identification2 = "delete";
                	}
            	}else{
            		ctrl.client.identification2 = "delete";
            	}
            	if(document.getElementById("clientImgArea3") != null){
                	if(document.getElementById("clientImgArea3").getElementsByClassName("dropzoneImageThumb")[0] == undefined){
                		ctrl.client.identification3 = "delete";
                	}
            	}else{
            		ctrl.client.identification3 = "delete";
            	}
            	if(document.getElementById("clientImgArea4") != null){
                	if(document.getElementById("clientImgArea4").getElementsByClassName("dropzoneImageThumb")[0] == undefined){
                		ctrl.client.identification4 = "delete";
                	}
            	}else{
            		ctrl.client.identification4 = "delete";
            	}

                ctrl.setPaymentMethod();

                var editData = angular.copy(ctrl.client);
                if(editData.loginPassword){
                    editData.password = editData.loginPassword;
                    delete editData.loginPassword;
                }else{
                    delete editData.password;
                }
                if(ctrl.paramCheck == 'ng'){
                    delete editData.email;
                }
                delete editData.lastLogin;
                delete editData.loginPasswordConfirm;
                if(editData.prefectureId && editData.prefectureId != "null"){
                    editData.prefectureId = parseInt(editData.prefectureId, 10);
                }else{
                    editData.prefectureId = null;
                }
                if(editData.agencyId && editData.agencyId != "null"){
                    editData.agencyId = parseInt(editData.agencyId, 10);
                }else{
                    editData.agencyId = null;
                }
                delete editData.agencyName;
                delete editData.agencyKana;
                delete editData.agencyCode;
                editData.paymentType = parseInt(editData.paymentType, 10);
                clientResource.edit({edit:editData,client:ctrl.client,id:editData.id}, function (data) {
                    bootstrapModal.alert('クライアントが保存されました').result.then(function () {
                        $window.location.reload();
                    });
                }, function (err) {
                    console.log(err);
                    errorHandler.handle(err);
                });
            }

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }

            ctrl.isMatch = function(checkValue, key){
                return angular.equals(checkValue, key);
            };

            ctrl.selectTestFlg = function (value) {
                ctrl.client.testFlg = value;
            };

        }
    ]);
})();