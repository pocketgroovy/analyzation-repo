/**
 * Created by k-kato on 2016/10/18.
 */
(function(){
    'use strict';
    var app = angular.module('BijinApp');
    app.controller('ClientInputController',
        ['$scope','$location', '$anchorScroll', '$timeout', '$sce','corporateAbbreviationValue','usageCorporateAbbreviationValue','clientUploadIdentification','clientSelectPaymentmethod','clientWebResource','$window','mailcheckResource', 'errorHandler', 'bootstrapModal', 'costUtilService', 'castGenreValue', 'prefectureValue', 'phoneNumberService','yubinbangoService', 'materialInIndustryValue', 'industryGroupValue','inputValidator',
            function($scope, $location, $anchorScroll, $timeout, $sce, corporateAbbreviationValue,usageCorporateAbbreviationValue,clientUploadIdentification,clientSelectPaymentmethod,clientWebResource,$window,mailcheckResource, errorHandler, bootstrapModal, costUtilService, castGenreValue, prefectureValue, phoneNumberService, yubinbangoService, materialInIndustryValue, industryGroupValue, inputValidator) {
                var arg = new Object;
                
                // 変数pairにURLの?の後ろを&で区切ったものを配列にして代入
                var pair=location.search.substring(1).split('&');
                // location.search.substring(1)は、URLから最初の1文字 (?記号) を除いた文字列を取得する
                // .split('&')は&で区切り配列に分割する

                // for文でrairがある限りループさせる
                for(var i=0;pair[i];i++) {

                    // 変数kvにpairを=で区切り配列に分割する
                    var kv = pair[i].split('=');// kvはkey-value

                    // 最初に定義したオブジェクトargに連想配列として格納
                    arg[kv[0]] = kv[1];  // kv[0]がkey,kv[1]がvalue
                }
                $timeout(function() {
                    if(arg.anchor || arg.error){
                    	/*
                        $location.hash('regist');
                        $anchorScroll();
                        */
                    }
                }, 500);

                var savePositionFlowList;

                var ctrl = this;
                ctrl.sent = false;
                ctrl.mailcheck = false;
                ctrl.invalid = false;
                ctrl.emergencyContactIsValid = true;

                ctrl.client = {
                		staffDivision : null,
                		staffPosition : null
                };

                ctrl.prefectureValue = prefectureValue;

                ctrl.selectItem = corporateAbbreviationValue;
                ctrl.radioItem = usageCorporateAbbreviationValue;
                ctrl.radioItem2 = clientSelectPaymentmethod;
                ctrl.checkItem = clientUploadIdentification;
                ctrl.radioSelected = null;
                ctrl.selectValue = null;
                ctrl.confirmFlag = false;
                ctrl.emergencyContactIsValidPattern = true;
                ctrl.materialInIndustry = materialInIndustryValue;
                ctrl.industryGroup = industryGroupValue;
                ctrl.industryTypeList = [];

                // 法人略語あり:NGメールドメイン			
                const CONST_NOU_USED_DOMAINS = /@(gmail.com|yahoo.co.jp|icloud.com|i.softbank.jp|ezweb.ne.jp|docomo.ne.jp|nifty.com|hotmail.co.jp|hotmail.com)\s*$/;

                const CONST_URL_IS_AGENCY = "/client/public/register/agency";

                const CONST_SCROLL_TO_ID_FLOW_LIST = "flow_list";

                const CONST_SCROLL_TO_ID_FLOW_LIST_SCROLL = "flow_list_scroll";

                const CONST_SCROLL_TO_ID_HEADER = "header";

                const CONST_SCROLL_TO_TOP = "top";

                // 「法人略語」項目監視
                $scope.$watch('ctrl.client.usageCorporateAbbreviation', function (newValue, oldValue) {
                    ctrl.imageClear();
                });

                ctrl.agentGotoLink = function (move) {
                    $('body,html').animate({
                        scrollTop: $(move).offset().top,
                      },400,'swing');

                    ctrl.openMenu = false;
                    return false;
                }

                ctrl.passwordChange = function(password){
                	var chenged = "";
                	if(password != null){
	                	for(var i=0;i < password.length;i++){
	                		chenged = chenged + "*";
	                	}
                	}
                	return chenged;
                }

                 /**
				 * キャストをセット
                 * @param key
                 */
                ctrl.setCast = function(cast) {
                	ctrl.cast = cast;
				}

				/**
				 * エージェント情報をセット
                 */
                ctrl.setAgent = function(agent) {
                	ctrl.agent = agent;

                    //facebookリンク動的変化
                    var facebookUrl = "https://www.facebook.com/plugins/like.php?href=http%3A%2F%2F192.168.56.20%3A8080%2Fclient%2Fpublic%2Fregister%2Fagency%3Fcode%3D"
                                        +ctrl.agent.code+
                                        "&width=161&layout=button_count&action=like&size=small&show_faces=false&share=true&height=46&appId";
                    ctrl.facebookLink = $sce.trustAsResourceUrl(facebookUrl);
				}

				//生年月日から年齢計算
                ctrl.calculateAge = function (birthday) {
                    if(birthday){
                        var birth = birthday.split('-');
                        var today = new Date();
                        if ( parseInt(birth[1], 10) * 100 + parseInt(birth[2], 10) > (today.getMonth() + 1) * 100 + today.getDate() ) {
                            return today.getFullYear() - parseInt(birth[0], 10) - 1 + '歳';
                        }
                        return today.getFullYear() - parseInt(birth[0], 10) + '歳';
                    }else {
                        return '未設定'
                    }
                }

                /**
                 * 都道府県取得
                 * @param notice
                 */
                ctrl.getPrefecture = function(prefectureId){
                    return ctrl.prefectureValue[prefectureId];
                }

                /**
                 * 性別取得
                 * @param notice
                 */
                ctrl.genderJa = function(gender){
                    if(gender == "male"){
                        return "男性";
                    }else if (gender == "female"){
                        return "女性";
                    }else if (gender == "extra"){
                        return "その他";
                    }else {
                        return "未設定";
                    }
                }

                ctrl.getImagePathOrNoImage = function(image) {
                    return (image) ? image : "";
                }

                // 料金シミュレーション システム利用料 算出
                $scope.$watch('ctrl.appearanceFee', function (newValue, oldValue) {
                    ctrl.matchingCommissionCost = costUtilService.calcSystemCost(newValue);
                });

                // 料金シミュレーション 合計金額 算出
                $scope.$watchGroup(['ctrl.appearanceFee', 'ctrl.applicantCount'], function (newValue, oldValue) {
                    if (newValue[0] != null && newValue[1] != null) {
                        var appearanceFee = newValue[0];
                        var applicantCount = newValue[1];
                        var matchingCommissionCost = ctrl.matchingCommissionCost;

                        ctrl.result = (appearanceFee * applicantCount) + (matchingCommissionCost * applicantCount);
                    } else {
                        ctrl.result = null;
                    }
                });

                // キャストジャンル表示
                ctrl.displayCastGenre = function(cast) {
                    var castGenreText = "";
                    for (var i = 0; i < cast.castGenreIdList.length; i++) {
                        if (i == cast.castGenreIdList.length - 1) {
                            castGenreText += castGenreValue[cast.castGenreIdList[i]];
                        } else {
                            castGenreText += castGenreValue[cast.castGenreIdList[i]] + " / ";
                        }
                    }
                    return castGenreText;
                }

                ctrl.paddingZero = function (num, digit) {
                    return ('0000' + num).slice(-1 * digit);
                }

                ctrl.calcAge = function(date){

                    if(date){
                        var birth = new Date(date); // ここに誕生日を書いてください
                        var y2 = ctrl.paddingZero(birth.getFullYear(), 4);
                        var m2 = ctrl.paddingZero(birth.getMonth() + 1, 2);
                        var d2 = ctrl.paddingZero(birth.getDate(), 2);

                        var today = new Date();
                        var y1 = ctrl.paddingZero(today.getFullYear(), 4);
                        var m1 = ctrl.paddingZero(today.getMonth() + 1, 2);
                        var d1 = ctrl.paddingZero(today.getDate(), 2);

                        return "（" + Math.floor((Number(y1 + m1 + d1) - Number(y2 + m2 + d2)) / 10000) + "歳）";
                    }else{
                        return "";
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
                    ctrl.imageClear();
                }

                // 「本人確認書類」項目　イメージ選択情報リセット
                ctrl.imageClear = function(){
                	ctrl.client.img1 = null;
            		ctrl.client.img2 = null;
            		ctrl.client.img3 = null;
                    ctrl.client.img4 = null;

                    ctrl.previewImg1 = null;
                    ctrl.previewImg2 = null;
                    ctrl.previewImg3 = null;
                    ctrl.previewImg4 = null;
                    
                    if(document.getElementById("clientImgArea1") != undefined){
                        angular.element(document.getElementById("clientImgArea1").getElementsByClassName("dropzoneImageThumb")[0]).remove();
                        angular.element(document.getElementById("clientImgArea2").getElementsByClassName("dropzoneImageThumb")[0]).remove();
                        angular.element(document.getElementById("clientImgArea3").getElementsByClassName("dropzoneImageThumb")[0]).remove();
                        angular.element(document.getElementById("clientImgArea4").getElementsByClassName("dropzoneImageThumb")[0]).remove();
                        angular.element(document.getElementById("clientImgArea5").getElementsByClassName("dropzoneImageThumb")[0]).remove();
                        angular.element(document.getElementById("clientImgArea6").getElementsByClassName("dropzoneImageThumb")[0]).remove();
                    }
                }

                ctrl.validateEmergencyContact = function () {
                    ctrl.emergencyContactIsValid = phoneNumberService.validateEmergencyContact(ctrl.client.emergencyContact1, ctrl.client.emergencyContact2, ctrl.client.emergencyContact3);
                    ctrl.emergencyContactIsValidPattern = (ctrl.isNumber(ctrl.client.emergencyContact1) && ctrl.isNumber(ctrl.client.emergencyContact2) && ctrl.isNumber(ctrl.client.emergencyContact3));
                }

                ctrl.validateAddress1 = function () {
                    var inputValue = ctrl.client.address1;
                    ctrl.invalidCharacter1 =  inputValidator.checkConstainMachineDependentCharater(inputValue);
                }

                ctrl.validateAddress2 = function () {
                    var inputValue = ctrl.client.address2;
                    ctrl.invalidCharacter2 =  inputValidator.checkConstainMachineDependentCharater(inputValue);
                }
                ctrl.isNumber = function(phoneNumber) {
                    if (!phoneNumber) {
                        return true;
                    }
                    let urlRegex = new RegExp("^[0-9]+$");
                    return urlRegex.test(phoneNumber);

                }
                
                // 確認画面へ
                ctrl.changeConfirm = function(validate,mailcheck){
                    if (location.pathname === CONST_URL_IS_AGENCY) {
                        if (ctrl.confirmFlag === false) {
                            var posFlowList = document.getElementById(CONST_SCROLL_TO_ID_FLOW_LIST_SCROLL).offsetTop - document.getElementById(CONST_SCROLL_TO_ID_HEADER).offsetHeight;
                            savePositionFlowList = posFlowList;
                        }
                    }
                    //チェックしたか確認
                    if (!ctrl.client.check) {
                        bootstrapModal.alert('『利用規約の同意』にチェックを入れてください。');
                        return false;
                    }

                    // メール一致チェック
                    if(ctrl.client.email != ctrl.client.emailConfirm){
                        ctrl.invalid = true;
                        ctrl.isEmailError = true;
                        $location.hash('top');
                        $anchorScroll();
                        return false;
                    }

                		// メール存在チェック
					if(mailcheck){
						mailcheckResource.mailcheck(ctrl.client.email, function(data){
							ctrl.mailcheck = data.result;
						});
					}

                    // 決済方法チェック (法人略語あり & フリーアドレス & 請求書発行)
                    ctrl.invalidSettlement = ((ctrl.client.usageCorporateAbbreviation == "1" || ctrl.client.usageCorporateAbbreviation == "2") 
                                                        && CONST_NOU_USED_DOMAINS.test(ctrl.client.email) 
                                                        && ctrl.client.settlement === "請求書発行");
                    
                    $timeout(function() {
	                    if(ctrl.mailcheck || validate || (ctrl.client.usageCorporateAbbreviation === void 0) || (!ctrl.client.settlement) && ctrl.client.usageCorporateAbbreviation != 0|| ctrl.invalidSettlement || !ctrl.emergencyContactIsValid || !ctrl.emergencyContactIsValidPattern || ctrl.invalidCharacter1 || ctrl.invalidCharacter2){
                            $location.hash(ctrl.getScrollToId(location.pathname));
                            $anchorScroll();
                            ctrl.invalid = true;
                            return true;
                        }

	                	ctrl.confirmFlag = !ctrl.confirmFlag;
	                    ctrl.client.tel = ctrl.client.tel1 + "-" + ctrl.client.tel2 + "-" + ctrl.client.tel3;
	                    ctrl.client.zip = ctrl.client.zip1 + "-" + ctrl.client.zip2;
	                    ctrl.client.emergencyContact = ctrl.client.emergencyContact1 ? (ctrl.client.emergencyContact1 + "-" + ctrl.client.emergencyContact2 + "-" + ctrl.client.emergencyContact3) : null;

	                    // 法人略語「なし」を選択していたら、決済方法は強制的に未選択(デフォルトは「カード決済」)とする
	                    if (ctrl.client.usageCorporateAbbreviation == 0) {
	                    	ctrl.client.settlement = null;
	                    }

	                	if(ctrl.confirmFlag && ctrl.client.hasOwnProperty('userIdentification') && (ctrl.client.userIdentification[1] || ctrl.client.userIdentification[2]) && (ctrl.client.usageCorporateAbbreviation == 0)){
	                		if(ctrl.client.userIdentification[1]){
	                			var upImg1 = "";
	                			if(document.getElementById("clientImgArea1").getElementsByClassName("dropzoneImageThumb")[0] != undefined) {
	                				var cloneUpImg1 = angular.copy(document.getElementById("clientImgArea1").getElementsByClassName("dropzoneImageThumb")[0]);
	                				upImg1 = cloneUpImg1.style.backgroundImage;
	                				if(upImg1.substr(0,5) != 'url(\"') upImg1 = '\"' + upImg1;
	                				if(upImg1.substr(-2) != '\")') upImg1 = upImg1 + '\"';
	                				upImg1 = upImg1.slice(5);
	                				upImg1 = upImg1.slice(0, -2);
	                				ctrl.previewImg1 = upImg1;
	                			}

	                			var upImg2 = "";
	                			if(document.getElementById("clientImgArea2").getElementsByClassName("dropzoneImageThumb")[0] != undefined) {
	                				var cloneUpImg2 = angular.copy(document.getElementById("clientImgArea2").getElementsByClassName("dropzoneImageThumb")[0]);
	                				upImg2 = cloneUpImg2.style.backgroundImage;
	                				if(upImg2.substr(0,5) != 'url(\"') upImg2 = '\"' + upImg2;
	                				if(upImg2.substr(-2) != '\")') upImg2 = upImg2 + '\"';
	                				upImg2 = upImg2.slice(5);
	                				upImg2 = upImg2.slice(0, -2);
	                				ctrl.previewImg2 = upImg2;
	                			}
		                    }

		                    if(ctrl.client.userIdentification[2]){
		                    	var upImg1 = "";
	                			if(document.getElementById("clientImgArea3").getElementsByClassName("dropzoneImageThumb")[0] != undefined) {
	                				var cloneUpImg1 = angular.copy(document.getElementById("clientImgArea3").getElementsByClassName("dropzoneImageThumb")[0]);
	                				upImg1 = cloneUpImg1.style.backgroundImage;
	                				if(upImg1.substr(0,5) != 'url(\"') upImg1 = '\"' + upImg1;
	                				if(upImg1.substr(-2) != '\")') upImg1 = upImg1 + '\"';
	                				upImg1 = upImg1.slice(5);
	                				upImg1 = upImg1.slice(0, -2);
	                				ctrl.previewImg1 = upImg1;
	                			}

	                			var upImg2 = "";
	                			if(document.getElementById("clientImgArea4").getElementsByClassName("dropzoneImageThumb")[0] != undefined) {
	                				var cloneUpImg2 = angular.copy(document.getElementById("clientImgArea4").getElementsByClassName("dropzoneImageThumb")[0]);
	                				upImg2 = cloneUpImg2.style.backgroundImage;
	                				if(upImg2.substr(0,5) != 'url(\"') upImg2 = '\"' + upImg2;
	                				if(upImg2.substr(-2) != '\")') upImg2 = upImg2 + '\"';
	                				upImg2 = upImg2.slice(5);
	                				upImg2 = upImg2.slice(0, -2);
	                				ctrl.previewImg2 = upImg2;
	                			}
		                    	var upImg3 = "";
		                    	if(document.getElementById("clientImgArea5").getElementsByClassName("dropzoneImageThumb")[0] != undefined) {
		                    		var cloneUpImg3 = angular.copy(document.getElementById("clientImgArea5").getElementsByClassName("dropzoneImageThumb")[0]);
		                    		upImg3 = cloneUpImg3.style.backgroundImage;
		                    		if(upImg3.substr(0,5) != 'url(\"') upImg3 = '\"' + upImg3;
		                    		if(upImg3.substr(-2) != '\")') upImg3 = upImg3 + '\"';
		                    		upImg3 = upImg3.slice(5);
		                    		upImg3 = upImg3.slice(0, -2);
		                    		ctrl.previewImg3 = upImg3;
		                    	}
		                    	var upImg4 = "";
		                    	if(document.getElementById("clientImgArea6").getElementsByClassName("dropzoneImageThumb")[0] != undefined) {
		                    		var cloneUpImg4 = angular.copy(document.getElementById("clientImgArea6").getElementsByClassName("dropzoneImageThumb")[0]);
		                    		upImg4 = cloneUpImg4.style.backgroundImage;
		                    		if(upImg4.substr(0,5) != 'url(\"') upImg4 = '\"' + upImg4;
		                    		if(upImg4.substr(-2) != '\")') upImg4 = upImg4 + '\"';
		                    		upImg4 = upImg4.slice(5);
		                    		upImg4 = upImg4.slice(0, -2);
		                    		ctrl.previewImg4 = upImg4;
		                    	}
		                    }
	                	}
	                	
	                		// アイコン
	                	if (ctrl.confirmFlag) {
							var uploadIcon = "";
							if (document.getElementById("client_icon").getElementsByClassName("dropzoneImageThumb")[0] != undefined) {
								var image = angular.copy($window.document.getElementById("client_icon").getElementsByClassName("dropzoneImageThumb")[0]);
								uploadIcon = image.style.backgroundImage;
								if (uploadIcon.substr(0,5) != 'url(\"') uploadIcon = '\"' + uploadIcon;
								if (uploadIcon.substr(-2) != '\")') uploadIcon = uploadIcon + '\"';
								uploadIcon = uploadIcon.slice(5);
								uploadIcon = uploadIcon.slice(0, -2);
								ctrl.previewIcon = uploadIcon;
							}
	                	}
                        $scope.$watch(ctrl.confirmFlag, function() {
                            $scope.$evalAsync(function() {
                                $('html, body').animate({
                                    scrollTop: ctrl.getPositionFlowList()
                                }, 1);
                            });
                        });
                        ctrl.invalid = false;
                    }, 500);
                }

                ctrl.getPositionFlowList = function () {
                    if (location.pathname === CONST_URL_IS_AGENCY && ctrl.confirmFlag === false) {
                        return savePositionFlowList;
                    }
                    return 0;
                }

                ctrl.getScrollToId = function (pathName) {
                    if (pathName === CONST_URL_IS_AGENCY) {
                        return CONST_SCROLL_TO_ID_FLOW_LIST;
                    } else {
                        return CONST_SCROLL_TO_TOP;
                    }
                }
                
                ctrl.radioSelect = function(radio){
                	ctrl.client.radioSelected = radio;
                }
                ctrl.setSelectValue = function(select){
                	ctrl.client.selectValue = select;
                }
                
                ctrl.checkRadio = function(key,defaultValue){
                	if(key == defaultValue){
                		ctrl.radioSelected = defaultValue;
                		return true;
                	}else{
                		return false;
                	}
                }
                

	            //決済方法の項目にクリックされたときの処理
	            ctrl.inputSettlement = function (value) {
	                ctrl.client.settlement = value;
	            }
	            
	            //ラジオボタン用チェックを入れるべきか判定
	            ctrl.isMatch = function(checkValue, key){
	                return angular.equals(checkValue, key);
	            }
                
                ctrl.selectInit = function(selectedValue){
                	for(var i = 0;i < ctrl.selectItem.length;i++){
                		if(ctrl.selectItem[i].value == selectedValue){
                			$scope.selectValue = ctrl.selectItem[i];
                		}
                	}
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

                        ctrl.client.prefectureId = "" + addressList[1][0]
                    }
                    ctrl.client.address1 = address1;
                    ctrl.client.address2 = address2;
                    ctrl.invalidCharacter1 =  inputValidator.checkConstainMachineDependentCharater(ctrl.client.address1);
                    ctrl.invalidCharacter2 =  inputValidator.checkConstainMachineDependentCharater(ctrl.client.address2);
                }

                // Get file address and assign data
                ctrl.getYubinbango = function () {
                    if (ctrl.client.zip1) {
                        yubinbangoService.addScriptyYubinbango(ctrl.client.zip1);
                    }
                }

                ctrl.changeIndustryTypeList = function (industryGroup) {
                    if (industryGroup) {
                        ctrl.industryTypeList = industryGroup.hasIndustryType;
                    } else {
                        ctrl.industryTypeList = [];
                    }
                    ctrl.client.industryType = null;
                    return ctrl.industryTypeList;
                }

	            // 保存
	            ctrl.save = function(cast) {
	            	ctrl.client.industryGroup = ctrl.client.industryGroup.id;
	            	ctrl.client.industryType = ctrl.client.industryType.id;
	                clientWebResource.regist({client: ctrl.client, icon: ctrl.client.icon == null ? null : ctrl.client.icon[0], image1: ctrl.client.img1 == null ? null : ctrl.client.img1[0], image2: ctrl.client.img2 == null ? null : ctrl.client.img2[0], image3: ctrl.client.img3 == null ? null : ctrl.client.img3[0], image4: ctrl.client.img4 == null ? null : ctrl.client.img4[0]},function (data) {
	                	$window.location.href = "/client/public/register?sent=0";
	                }, function (err) {
	                    errorHandler.handle(err);
	                    console.log(err);
					});
	            }

                ctrl.showPassword = function() {
                    if(document.getElementById("password") != undefined){
                        document.getElementById("password").type = 'password';
                        document.getElementsByClassName("lp-register-form__td_hide-password-icon")[0].style.display = 'block';
                        document.getElementsByClassName("lp-register-form__td_show-password-icon")[0].style.display = 'none';
                        
                    }
                }

                ctrl.hidePassword = function() {
                    if(document.getElementById("password") != undefined){
                        document.getElementById("password").type = 'text';
                        document.getElementsByClassName("lp-register-form__td_hide-password-icon")[0].style.display = 'none';
                        document.getElementsByClassName("lp-register-form__td_show-password-icon")[0].style.display = 'block';
                    }
                }
            }
        ]).factory('clientWebResource',["$resource",function($resource){
	        return $resource('/client/public/send-registration-mail/:id', { id:'@id' }, {
                regist: {
                    method:'POST', 
                    url:'/client/public/send-registration-mail/', 
                    transformRequest: function (data) {
                        var formData = new FormData();

                        var editData = angular.copy(data.client);
                        // フォームから除くため
                        delete editData.icon;
                        delete editData.preview;

                        formData.append("form", new Blob([angular.toJson(editData)], {type: "application/json"}));
                        if (data.icon == null || data.icon == 'undefined') {
                            formData.append("file", new Blob([angular.toJson(null)], {type: "application/json"}), null);
                        } else {
                            formData.append("file", data.icon, data.icon.name);
                        }
                        if(data.image1 == null || data.image1 == 'undefined'){
                        	formData.append("file", new Blob([angular.toJson(null)], {type: "application/json"}), null);
                        } else {
                            formData.append("file", data.image1, data.image1.name);
                        }
                        if(data.image2 == null || data.image2 == 'undefined'){
                        	formData.append("file", new Blob([angular.toJson(null)], {type: "application/json"}), null);
                        } else {
                            formData.append("file", data.image2, data.image2.name);
                        }
                        if(data.image3 == null || data.image3 == 'undefined'){
                        	formData.append("file", new Blob([angular.toJson(null)], {type: "application/json"}), null);
                        } else {
                            formData.append("file", data.image3, data.image3.name);
                        }
                        if(data.image4 == null || data.image4 == 'undefined'){
                        	formData.append("file", new Blob([angular.toJson(null)], {type: "application/json"}), null);
                        } else {
                            formData.append("file", data.image4, data.image4.name);
                        }
                        return formData;
                    }, 
                    headers: { 'Content-Type': undefined }
                }
        });
    }]).factory('mailcheckResource',["$resource",function($resource){
        return $resource('/client/public/mailcheck/:id', { id:'@id' }, {
            mailcheck: { method:'POST', url:'/client/public/mailcheck' }
    });
}]);
})();
