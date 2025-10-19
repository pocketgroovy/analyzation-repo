(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobRegisterStep3Controller',
        ['$scope', 'draftJobResource', 'errorHandler', 'hourValue', 'inputValidator', 'minValueShort', 'offerTypeToDoDateLabel', 'offerTypeToCandidateDateLabel', 'jobUtilService', '$timeout', 'bootstrapModal', '$window', '$rootScope', 'offerTypeResource',
        function($scope, draftJobResource, errorHandler, hourValue, inputValidator, minValueShort, offerTypeToDoDateLabel, offerTypeToCandidateDateLabel, jobUtilService, $timeout, bootstrapModal, $window, $rootScope, offerTypeResource) {

      var ctrl = this;
			// HBLAB 20210316 Default value to show or hide captions
      ctrl.showImg1CaptionOption = 0;
			ctrl.showImg2CaptionOption = 0;
			ctrl.showVideoCaptionOption = 0;
			ctrl.jobDetailsInvalidFlag = false;
      ctrl.init = function (client, job) {
			ctrl.client = client;
			ctrl.job = job;
				if (ctrl.job.snsUrl == null) {
					ctrl.job.snsUrl = "#PR"
				}
			ctrl.snsUrlTemp = ctrl.job.snsUrl;
			ctrl.clientPreparationDetailTemp = ctrl.job.clientPreparationDetail;
			ctrl.castPreparationTemp = ctrl.job.castPreparationDetail;
			ctrl.picture1CaptionTemp = ctrl.job.picture1Caption;
			ctrl.picture2CaptionTemp = ctrl.job.picture2Caption;
			ctrl.movieCaptionTemp = ctrl.job.movieCaption;

			ctrl.toggleTooltip = function ($event) {
				var e = $event.currentTarget;
				var parent = e.parentElement;
				parent.children[2].style.display = "block";
			};	

			ctrl.closeTooltip = function ($event) {
				var e = $event.currentTarget;
				var grandparent = e.parentElement.parentElement;
				grandparent.children[2].style.display = "none";
			}

			ctrl.copyText = function ($event) {
				var e = $event.currentTarget;
				var parent = e.parentElement;
				e.children[0].style.display = "block";
				var copyText = parent.children[0].textContent;
				navigator.clipboard.writeText(copyText);
			}

			ctrl.mouseLeave = function ($event) {
				var e = $event.currentTarget;
				e.children[0].style.display = "none";
			}

			ctrl.handleLinkHover = function ($event) {
				var e = $event.currentTarget;
				var parent = e.parentElement;
				parent.children[1].classList.add("underline");
			}

			ctrl.handleLinkLeave = function ($event) {
				var e = $event.currentTarget;
				var parent = e.parentElement;
				parent.children[1].classList.remove("underline");
			}
			
			offerTypeResource.getOfferFieldRequireValue({id:ctrl.job.offerType}, function (data) {
				ctrl.offerFieldRequire = data;
			});

			ctrl.showToDoDateLabel = offerTypeToDoDateLabel;	
    		ctrl.showToCandidateDateLabel = offerTypeToCandidateDateLabel;

			ctrl.hour = hourValue;
			ctrl.min = minValueShort;
			ctrl.workStartTimeMin = '0';
			ctrl.workEndTimeMin = '0';
			ctrl.workMeetingTimeMin = '0';
			ctrl.recruitmentStartTimeHour = '0';
			ctrl.recruitmentStartTimeMin = '0';
			ctrl.recruitmentEndTimeHour = '0';
			ctrl.recruitmentEndTimeMin = '0';
			ctrl.previewFlag = false;
			ctrl.nowDate = new Date();
			ctrl.workEndMaxDate = null;
			ctrl.workEndMinDate = new Date();
			ctrl.workStartMaxDate = null;
			ctrl.workStartMinDate = new Date();
			ctrl.yesterdayDate = moment(ctrl.nowDate - 86400000);
			ctrl.dateDiffError = false;

			const dateObject = new Date(ctrl.job.workStartDatetime);
			const tempDate = dateObject.setDate(dateObject.getDate() - 1);
			ctrl.maxDateRecruit =  new Date(tempDate);

			ctrl.dateWorkStart = new Date(ctrl.job.workStartDatetime).getDate();

			ctrl.movieCaptionError = inputValidator.checkConstainMachineDependentCharater(ctrl.job.movieCaption);
			ctrl.picture1CaptionError = inputValidator.checkConstainMachineDependentCharater(ctrl.job.picture1Caption);
			ctrl.picture2CaptionError = inputValidator.checkConstainMachineDependentCharater(ctrl.job.picture2Caption);
			ctrl.freeQuestion1Error = inputValidator.checkConstainMachineDependentCharater(ctrl.job.freeQuestion1);
			ctrl.freeQuestion2Error = inputValidator.checkConstainMachineDependentCharater(ctrl.job.freeQuestion2);
			ctrl.freeQuestion3Error = inputValidator.checkConstainMachineDependentCharater(ctrl.job.freeQuestion3);
			ctrl.freeQuestion4Error = inputValidator.checkConstainMachineDependentCharater(ctrl.job.freeQuestion4);
			ctrl.freeQuestion5Error = inputValidator.checkConstainMachineDependentCharater(ctrl.job.freeQuestion5);

			function convertFormDateToDate() {

				// カレンダーの時・分を数値に変換
				[
					"ctrl.recruitmentStartTimeHour", "ctrl.recruitmentStartTimeMin",
					"ctrl.recruitmentEndTimeHour", "ctrl.recruitmentEndTimeMin"].forEach(function(time) {
						if (time && time != "null") {
							time = parseInt(time, 10);
						} else {
							time = null;
						}
					});

				// 日付・時・分を一つのDate型の値にそれぞれ纏める
				
				ctrl.job.recruitmentStartDatetime = jobUtilService.convertFormToDate(ctrl.recruitmentStartDate, ctrl.recruitmentStartTimeHour, ctrl.min[ctrl.recruitmentStartTimeMin]);
				ctrl.job.recruitmentEndDatetime = jobUtilService.convertFormToDate(ctrl.recruitmentEndDate, ctrl.recruitmentEndTimeHour, ctrl.min[ctrl.recruitmentEndTimeMin]);
				ctrl.job.selectionAnnouncement = jobUtilService.convertFormToDate(ctrl.selectionAnnouncementDate, 0, 0);

			}

			/**
			 * SNS投稿のデフォルト値をセットする
			 */
			if (!ctrl.job.hasOwnProperty('snsUsage') || ctrl.job.snsUsage === null || ctrl.job.snsUsage === '') { 
				ctrl.job.snsUsage = 1;
			}

			/**
			 * SNS投稿時の必須事項の有無
			 */
			if (!ctrl.job.hasOwnProperty('snsPostCondition') || ctrl.job.snsPostCondition == null || ctrl.job.snsPostCondition == '') { 
				// 1: あり 0: なし（default: 0）
				ctrl.job.snsPostCondition = '0';
			}

			if (!ctrl.job.snsCheckOptionBeforePosting) {
				// 1: あり 0: なし（default: 0）
				ctrl.job.snsCheckOptionBeforePosting = '0';
			}

			/**
			 * 依頼主が用意するもの（チェックボックス）のデフォルト値をセットする。
			 */
			if (!ctrl.job.hasOwnProperty('clientPreparation') || ctrl.job.clientPreparation == null || ctrl.job.clientPreparation == '') {
				ctrl.clientPreparationShowing = [false, true, false, false, false, false, false, false, false];
			}

			// 【依頼主で用意するもの】をテキストから配列へ変換
			var tmpPreparationList = [];
			if (typeof (ctrl.job.clientPreparation) == "string" || ctrl.job.clientPreparation instanceof String) {
				var tmpPreparation = ctrl.job.clientPreparation.split(',');
				for (var i = 0; i < tmpPreparation.length; i++) {
					tmpPreparationList.push((tmpPreparation[i] == 1 ? true : false));
				}
			}
			ctrl.clientPreparationShowing = tmpPreparationList;

			/**
			 * 持参いただきたいもの（キャストが用意するもの）のデフォルト値をセットする
			 */
			if (!ctrl.job.hasOwnProperty('castPreparation') || ctrl.job.castPreparation == null || ctrl.job.castPreparation == '') {
				// 1: あり 0: なし (default : 0)
				ctrl.job.castPreparation = 0;
			}

            /**
             * 公開範囲選択 部分初期値設定
             */
            if (!ctrl.job.hasOwnProperty('openFlag') || ctrl.job.openFlag == null) {
                ctrl.job.openFlag = 1;
			}

		  if (ctrl.job.openForRecommend === false) {
			  ctrl.job.openForRecommend = 0;
		  } else {
			  ctrl.job.openForRecommend = 1;
		  }
	        // 値戻し
    		if (ctrl.job.hasOwnProperty('picture1Caption')) {
				// HBLAB 20210316 Change value to show or hide captions
				if (ctrl.job.picture1Caption == '' || !ctrl.job.picture1Caption) {
					ctrl.showImg1CaptionOption = 0;
				} else {
					ctrl.showImg1CaptionOption = 1;
				}
    			if (ctrl.job.picture1Caption == '直近のお顔がよく見えるバストアップ写真') {
    				ctrl.job.picture1CaptionType = 1;
    			} else if (ctrl.job.picture1Caption == '直近の全身のスタイルがわかる写真') {
    				ctrl.job.picture1CaptionType = 2;
    			} else if (ctrl.job.picture1Caption == '直近の髪型・髪色がわかる写真') {
    				ctrl.job.picture1CaptionType = 3;
    			} else {
    				ctrl.job.picture1CaptionType = 4;
    			}
    		}

    		if (ctrl.job.hasOwnProperty('picture2Caption')) {
				// HBLAB 20210316 Change value to show or hide captions
				if (ctrl.job.picture2Caption == '' || !ctrl.job.picture2Caption) {
					ctrl.showImg2CaptionOption = 0;
				} else {
					ctrl.showImg2CaptionOption = 1;
				}
				if (ctrl.job.picture2Caption == '直近のお顔がよく見えるバストアップ写真') {
    				ctrl.job.picture2CaptionType = 1;
    			} else if (ctrl.job.picture2Caption == '直近の全身のスタイルがわかる写真') {
    				ctrl.job.picture2CaptionType = 2;
    			} else if (ctrl.job.picture2Caption == '直近の髪型・髪色がわかる写真') {
    				ctrl.job.picture2CaptionType = 3;
    			} else {
    				ctrl.job.picture2CaptionType = 4;
    			}
    		}
    		
    		if (ctrl.job.hasOwnProperty('movieCaption')) {
				// HBLAB 20210316 Change value to show or hide captions
				if (ctrl.job.movieCaption == '' || !ctrl.job.movieCaption) {
					ctrl.showVideoCaptionOption = 0;
				} else {
					ctrl.showVideoCaptionOption = 1;
				}
				if (ctrl.job.movieCaption == '自己紹介動画を送ってください') {
    				ctrl.job.movieCaptionType = 1;
    			} else if (ctrl.job.movieCaption == '声が分かる動画を送ってください') {
    				ctrl.job.movieCaptionType = 2;
    			} else {
    				ctrl.job.movieCaptionType = 3;
    			}
    		}
    		
    		if (ctrl.job.hasOwnProperty('mainImg') && ctrl.job.mainImg == 'delete') {
    			delete ctrl.job.mainImg;
			}

			// 【公開日時】を日付に変換
			if (ctrl.job.recruitmentStartDatetime) {
				// Date型の日時を日付・時・分に分解
				var recruitmentStartDatetime = dateGet(ctrl.job.recruitmentStartDatetime);
				ctrl.recruitmentStartDate = new Date(recruitmentStartDatetime.date);
				ctrl.recruitmentStartTimeHour = String(recruitmentStartDatetime.hour);
				ctrl.recruitmentStartTimeMin = String(recruitmentStartDatetime.min/5);
			}

			// 【締切日時】を日付に変換
			if (ctrl.job.recruitmentEndDatetime) {
				var recruitmentEndDatetime = dateGet(ctrl.job.recruitmentEndDatetime);
				ctrl.recruitmentEndDate = new Date(recruitmentEndDatetime.date);
				ctrl.recruitmentEndTimeHour = String(recruitmentEndDatetime.hour);
				ctrl.recruitmentEndTimeMin = String(recruitmentEndDatetime.min/5);
			}

			// 【選考結果発表日】を日付に変換
			if (ctrl.job.selectionAnnouncement) {
				var selectionAnnouncement = dateGet(ctrl.job.selectionAnnouncement);
				ctrl.selectionAnnouncementDate = new Date(selectionAnnouncement.date);
			}		
		}

		/**
		 * 依頼主で用意するもの のrequired設定
		 * 要素毎にng-requiredを設定してしまうと全て満たさないと満足させられなくなる
		 */
		ctrl.clientPreparationRequired = function () {
			return (ctrl.clientPreparationShowing && ctrl.clientPreparationShowing.indexOf(true) > -1) ? false : true;
		}

		$scope.$watchGroup(['ctrl.recruitmentStartDate', 'ctrl.recruitmentStartTimeHour', 'ctrl.recruitmentStartTimeMin'], function () {
			var tempDate = new Date(ctrl.job.workStartDatetime);
			tempDate.setHours(0);
			tempDate.setMinutes(0);
			if (ctrl.recruitmentStartDate >= tempDate) {
				ctrl.checkRecruitmentStartDateError = true;
			} else {
				ctrl.checkRecruitmentStartDateError = false;
			}

			var tempNowDate = ctrl.nowDate;
			tempNowDate.setHours(0);
			tempNowDate.setMinutes(0);
			tempNowDate.setSeconds(0);
			tempNowDate.setMilliseconds(0);
			if(ctrl.recruitmentStartDate < tempNowDate){
				ctrl.checkRecruitmentStartDateWithNowDate = true;
			} else {
				ctrl.checkRecruitmentStartDateWithNowDate = false;
			}
		});

		$scope.$watchGroup(["ctrl.recruitmentEndDate", "ctrl.recruitmentStartDate"], function () {
			if (ctrl.recruitmentEndDate < ctrl.recruitmentStartDate){
				ctrl.checkRecruitmentStartAndEnd = true;
			} else {
				ctrl.checkRecruitmentStartAndEnd = false;
			}
		});

		$scope.$watchGroup(["ctrl.recruitmentEndDate", "ctrl.recruitmentEndTimeHour", "ctrl.recruitmentEndTimeMin"], function () {
			var tempDate = new Date(ctrl.job.workStartDatetime);
			tempDate.setHours(0);
			tempDate.setMinutes(0);
			if (ctrl.recruitmentEndDate >= tempDate) {
				ctrl.checkRecruitmentEndDateError = true;
			} else {
				ctrl.checkRecruitmentEndDateError = false;
			}

			var tempNowDate = ctrl.nowDate;
			tempNowDate.setHours(0);
			tempNowDate.setMinutes(0);
			tempNowDate.setSeconds(0);
			tempNowDate.setMilliseconds(0);
			if(ctrl.recruitmentEndDate < tempNowDate){
				ctrl.checkRecruitmentEndDateWithNowDate = true;
			} else {
				ctrl.checkRecruitmentEndDateWithNowDate = false;
			}
		});

		$scope.$watchGroup(["ctrl.selectionAnnouncementDate", "ctrl.recruitmentEndDate"], function () {
			var tempDateRecruitEndDate = new Date(ctrl.recruitmentEndDate);
			tempDateRecruitEndDate.setHours(0);
			tempDateRecruitEndDate.setMinutes(0);
			if (ctrl.selectionAnnouncementDate < tempDateRecruitEndDate) {
				ctrl.checkSelectionAnnouncementDateForRecruitmentEndDate = true;
			} else {
				ctrl.checkSelectionAnnouncementDateForRecruitmentEndDate = false;
			}

			var tempDate = new Date(ctrl.job.workStartDatetime);
			tempDate.setHours(0);
			tempDate.setMinutes(0);
			if (ctrl.selectionAnnouncementDate >= tempDate) {
				ctrl.checkSelectionAnnouncementDateForWorkStartDate = true;
			} else {
				ctrl.checkSelectionAnnouncementDateForWorkStartDate = false;
			}
		})

			/**
		 * 下書き保存したあとプレビューへ遷移
		 */
    	ctrl.draftAnd = function(action) {

			var dest = '';
			if (action == 'go') {
				dest = '/client/recruitment/4/' + ctrl.job.jobToken;
				ctrl.isSavedDraft = false;
			} else if (action == 'back') {
				dest = '/client/recruitment/2/' + ctrl.job.jobToken;
				ctrl.isSavedDraft = true;
			} else if (action == 'no') {
				dest = '/client/job?tab=0';
				ctrl.isSavedDraft = true;
			}

			//SNSについて
			if(ctrl.job.snsUsage){
				ctrl.snsUsageOn = true;
			}else{
				ctrl.snsUsageOff = true;
			}

            // 応募時に確認したい画像キャプション1の変換
            var picture1Caption = '';
			// HBLAB 20210316 Add condition to show or hide captions
            if (ctrl.showImg1CaptionOption == 1) {
				if (ctrl.job.picture1CaptionType == 1) {
					picture1Caption = '直近のお顔がよく見えるバストアップ写真';
				} else if (ctrl.job.picture1CaptionType == 2) {
					picture1Caption = '直近の全身のスタイルがわかる写真';
				} else if (ctrl.job.picture1CaptionType == 3) {
					picture1Caption = '直近の髪型・髪色がわかる写真';
				} else if (ctrl.job.picture1CaptionType == 4) {
					picture1Caption = ctrl.job.picture1Caption;
				}
			}
            ctrl.job.picture1Caption = picture1Caption;

            // 応募時に確認したい画像キャプション2の変換
            var picture2Caption = '';
			// HBLAB 20210316 Add condition to show or hide captions
			if (ctrl.showImg2CaptionOption == 1) {
				if (ctrl.job.picture2CaptionType == 1) {
					picture2Caption = '直近のお顔がよく見えるバストアップ写真';
				} else if (ctrl.job.picture2CaptionType == 2) {
					picture2Caption = '直近の全身のスタイルがわかる写真';
				} else if (ctrl.job.picture2CaptionType == 3) {
					picture2Caption = '直近の髪型・髪色がわかる写真';
				} else if (ctrl.job.picture2CaptionType == 4) {
					picture2Caption = ctrl.job.picture2Caption;
				}
			}
            ctrl.job.picture2Caption = picture2Caption;
            
            var movieCaption = '';
			// HBLAB 20210316 Add condition to show or hide captions
			if (ctrl.showVideoCaptionOption == 1) {
				if (ctrl.job.movieCaptionType == 1) {
					movieCaption = '自己紹介動画を送ってください';
				} else if (ctrl.job.movieCaptionType == 2) {
					movieCaption = '声が分かる動画を送ってください';
				} else if (ctrl.job.movieCaptionType == 3) {
					movieCaption = ctrl.job.movieCaption;
				}
			}
            ctrl.job.movieCaption = movieCaption;

			// 日付型の計算
			["ctrl.recruitmentStartTimeHour", "ctrl.recruitmentStartTimeMin",
			"ctrl.recruitmentEndTimeHour", "ctrl.recruitmentEndTimeMin",
			"ctrl.workStartTimeHour", "ctrl.workStartTimeMin",
			"ctrl.workEndTimeHour", "ctrl.workEndTimeMin",
			"ctrl.workMeetingTimeHour", "ctrl.workMeetingTimeMin",
			].forEach(function (time) {
				if (time && time != "null") {
					time = parseInt(time, 10);
				} else {
					time = null;
				}
			});

			ctrl.job2 = angular.copy(ctrl.job);

			// snsUsageを数値へ変換
			ctrl.job2.snsUsage = parseInt(ctrl.job2.snsUsage, 10);

			// 日付・時・分を一つのDate型の値にそれぞれ纏める
			ctrl.job2.recruitmentStartDatetime = dateSet(ctrl.recruitmentStartDate, ctrl.recruitmentStartTimeHour, ctrl.min[ctrl.recruitmentStartTimeMin]);
			ctrl.job2.recruitmentEndDatetime = dateSet(ctrl.recruitmentEndDate, ctrl.recruitmentEndTimeHour, ctrl.min[ctrl.recruitmentEndTimeMin]);
			ctrl.job2.workStartDatetime = dateSet(ctrl.workStartDate, ctrl.workStartTimeHour, ctrl.min[ctrl.workStartTimeMin]);
			ctrl.job2.workEndDatetime = dateSet(ctrl.workEndDate, ctrl.workEndTimeHour, ctrl.min[ctrl.workEndTimeMin]);
			ctrl.job2.workMeetingDatetime = dateSet(ctrl.workMeetingDate, ctrl.workMeetingTimeHour, ctrl.min[ctrl.workMeetingTimeMin]);
			ctrl.job2.selectionAnnouncement = dateSet(ctrl.selectionAnnouncementDate, 0, 0);
			ctrl.job2.snsUsage = parseInt(ctrl.job2.snsUsage, 10);

			// 数値変換 (String > int)
			ctrl.job2.snsPostCondition = parseInt(ctrl.job2.snsPostCondition, 10);
			ctrl.job2.snsPostCount = parseInt(ctrl.job2.snsPostCount, 10);
			ctrl.job2.snsCheckOptionBeforePosting = parseInt(ctrl.job2.snsCheckOptionBeforePosting, 10);

			var clientPreparationList = [];

			for (var i = 0; i < ctrl.clientPreparationShowing.length; i++) {
				var tmp = 0;
				// if (ctrl.job2.clientPreparation.indexOf(i) >= 0) {
				tmp = ctrl.clientPreparationShowing[i] ? 1 : 0;
				// }
				// clientPreparationList.push(ctrl.job2.clientPreparation[i] ? 1 : 0);
				clientPreparationList.push(tmp);
			}
			ctrl.job2.clientPreparation = clientPreparationList.join(',');
            
			// 下書きしてstep4へ遷移
			var jobId = ctrl.job2.id;
    		draftJobResource.draftRecruitmentOffer({job: ctrl.job2, isSavedDraft: ctrl.isSavedDraft}, function (data) {
    			if (!jobId) {
    				$rootScope.$emit("onConversionPage");
    			}
    			// jobから必要情報取得
    			if (data.mainImg) { ctrl.job.mainImg = data.mainImg; }
    			if (data.img1) { ctrl.job.img1 = data.img1; }
    			if (data.img2) { ctrl.job.img2 = data.img2; }
    			if (data.img3) { ctrl.job.img3 = data.img3; }

    			// token
    			if (data.jobToken) { ctrl.job.jobToken = data.jobToken; }
    				// set job-ID and version after saving a job edited.
    				ctrl.job2.id = data.id;
    				ctrl.job2.version = data.version;
				bootstrapModal.alert('オファーが下書き保存されました。').result.then(function () {
					$window.location.href = dest;
				});
    			}, function (err) {
				if(action == 'no' || action == 'back') {
					bootstrapModal.alert('オファーが下書き保存されました。').result.then(function () {
						$window.location.href = dest;
					});
				}
    				// errorHandler.handle(err);
    				console.log(err);
    			});


    		}

			ctrl.previewFlag = false;
			ctrl.nowDate = new Date();
			ctrl.workEndMaxDate = null;
			ctrl.workEndMinDate = new Date();
			ctrl.workStartMaxDate = null;
			ctrl.workStartMinDate = new Date();
			ctrl.yesterdayDate = moment(ctrl.nowDate - 86400000);
			ctrl.dateDiffError = false;

			function dateGet(ori){
				// Date型の値を日付・時・分に分解する
				if(ori){
					var dateData = new Date(ori);
					return {
						date: dateData.getFullYear() + "/" + (dateData.getMonth() + 1) + "/" + dateData.getDate(),
						hour:  dateData.getHours(),
						min: dateData.getMinutes()
					};
				}
			}

			function dateSet(date, hour, min) {
				// 日付・時・分をひとつのDate型の値に纏める
				if(!date) return null;
				return moment(Date.parse(date) + (parseInt(hour, 10) * 3600000) + (parseInt(min, 10) * 60000))._d;
			}

			ctrl.datePicker = function($event, openFlag){
				// カレンダーUIの設定
				$event.preventDefault();
				$event.stopPropagation();
				$timeout(function () {
					ctrl[openFlag] = !ctrl[openFlag];
				});
			}
			ctrl.checkMovieCaptionError = function (showVideoCaptionOption) {
				if (parseInt(showVideoCaptionOption) === 0) {
					if (inputValidator.checkConstainMachineDependentCharater(ctrl.job.movieCaption)) {
						ctrl.job.movieCaption = ctrl.movieCaptionTemp;
					}
					ctrl.movieCaptionError = false;
				} else {
					if (ctrl.job.movieCaptionType !== 3) {
						if (inputValidator.checkConstainMachineDependentCharater(ctrl.job.movieCaption)) {
							ctrl.job.movieCaption = ctrl.movieCaptionTemp;
						}
						ctrl.movieCaptionError = false;
					} else {
						ctrl.validateMovieCaption();
					}
				}
			}

			ctrl.validateMovieCaption = function () {
				var inputValue = ctrl.job.movieCaption;
				ctrl.movieCaptionError = inputValidator.checkConstainMachineDependentCharater(inputValue);
			};

			ctrl.checkPicture1CaptionError = function (showImg1CaptionOption) {
				if (parseInt(showImg1CaptionOption) === 0) {
					if (inputValidator.checkConstainMachineDependentCharater(ctrl.job.picture1Caption)) {
						ctrl.job.picture1Caption = ctrl.picture1CaptionTemp;
					}
					ctrl.picture1CaptionError = false;
				} else {
					if (ctrl.job.picture1CaptionType !== 4) {
						if (inputValidator.checkConstainMachineDependentCharater(ctrl.job.picture1Caption)) {
							ctrl.job.picture1Caption = ctrl.picture1CaptionTemp;
						}
						ctrl.picture1CaptionError = false;
					} else {
						ctrl.validatePicture1Caption();
					}
				}
			}

			ctrl.validatePicture1Caption = function () {
				var inputValue = ctrl.job.picture1Caption;
				ctrl.picture1CaptionError = inputValidator.checkConstainMachineDependentCharater(inputValue);
			};

			ctrl.checkPicture2CaptionError = function (showImg2CaptionOption) {
				if (parseInt(showImg2CaptionOption) === 0) {
					if (inputValidator.checkConstainMachineDependentCharater(ctrl.job.picture2Caption)) {
						ctrl.job.picture2Caption = ctrl.picture2CaptionTemp;
					}
					ctrl.picture2CaptionError = false;
				} else {
					if (ctrl.job.picture2CaptionType !== 4) {
						if (inputValidator.checkConstainMachineDependentCharater(ctrl.job.picture2Caption)) {
							ctrl.job.picture2Caption = ctrl.picture2CaptionTemp;
						}
						ctrl.picture2CaptionError = false;
					} else {
						ctrl.validatePicture2Caption();
					}
				}
			}

			ctrl.validatePicture2Caption = function () {
				var inputValue = ctrl.job.picture2Caption;
				ctrl.picture2CaptionError = inputValidator.checkConstainMachineDependentCharater(inputValue);
			};
			ctrl.validateFreeQuestion1 = function () {
				var inputValue = ctrl.job.freeQuestion1;
				ctrl.freeQuestion1Error = inputValidator.checkConstainMachineDependentCharater(inputValue);
			};
			ctrl.validateFreeQuestion2 = function () {
				var inputValue = ctrl.job.freeQuestion2;
				ctrl.freeQuestion2Error = inputValidator.checkConstainMachineDependentCharater(inputValue);
			};
			ctrl.validateFreeQuestion3 = function () {
				var inputValue = ctrl.job.freeQuestion3;
				ctrl.freeQuestion3Error = inputValidator.checkConstainMachineDependentCharater(inputValue);
			};
			ctrl.validateFreeQuestion4 = function () {
				var inputValue = ctrl.job.freeQuestion4;
				ctrl.freeQuestion4Error = inputValidator.checkConstainMachineDependentCharater(inputValue);
			};
			ctrl.validateFreeQuestion5 = function () {
				var inputValue = ctrl.job.freeQuestion5;
				ctrl.freeQuestion5Error = inputValidator.checkConstainMachineDependentCharater(inputValue);
			};

			ctrl.checkSnsUrlError = function (snsPostCondition) {
				if (parseInt(snsPostCondition) === 0) {
					if (inputValidator.checkConstainMachineDependentCharater(ctrl.job.snsUrl)) {
						ctrl.job.snsUrl = ctrl.snsUrlTemp;
					}
					ctrl.snsUrlError = false;
				} else {
					ctrl.validateSnsUrl();
				}
			}

			ctrl.validateSnsUrl = function () {
				var inputValue = ctrl.job.snsUrl;
				ctrl.snsUrlError = inputValidator.checkConstainMachineDependentCharater(inputValue);
			};

			ctrl.checkClientPreparationDetailError = function () {
				if (ctrl.clientPreparationShowing[0] === false) {
					if (inputValidator.checkConstainMachineDependentCharater(ctrl.job.clientPreparationDetail)) {
						ctrl.job.clientPreparationDetail = ctrl.clientPreparationDetailTemp;
					}
					ctrl.clientPreparationDetailError = false;
				} else {
					ctrl.validateClientPreparationDetail();
				}
			}

			ctrl.validateClientPreparationDetail = function () {
				var inputValue = ctrl.job.clientPreparationDetail;
				ctrl.clientPreparationDetailError = inputValidator.checkConstainMachineDependentCharater(inputValue);
			};

			ctrl.checkCastPreparationDetailError = function (castPreparationDetail) {
				if (parseInt(castPreparationDetail) === 0) {
					if (inputValidator.checkConstainMachineDependentCharater(ctrl.job.castPreparationDetail)) {
						ctrl.job.castPreparationDetail = ctrl.castPreparationTemp;
					}
					ctrl.castPreparationDetailError = false;
				} else {
					ctrl.validateCastPreparationDetail();
				}
			}

			ctrl.validateCastPreparationDetail = function () {
				var inputValue = ctrl.job.castPreparationDetail;
				ctrl.castPreparationDetailError = inputValidator.checkConstainMachineDependentCharater(inputValue);
			};
			ctrl.validateSelectionMethod = function () {
				var inputValue = ctrl.job.selectionMethod;
				ctrl.selectionMethodError = inputValidator.checkConstainMachineDependentCharater(inputValue);
			};
	
			ctrl.convertDateToJP = function (date) {
				if (date == "" || date == null || date == undefined) {
					return "";
				}
		
				let dateTime = date.split(' ')
				let yearMonthDay = dateTime[0];
				let time = dateTime[1];
				let year = yearMonthDay.split('/')[0];
				let month = yearMonthDay.split('/')[1];
				let day = yearMonthDay.split('/')[2];
				let hour = time.split(':')[0];
				let minute = time.split(':')[1];
		
				return `${year}年${month}月${day}日　${hour}:${minute}`;
			}

			/**
			 * 依頼主で用意するもの のrequired設定
			 * 要素毎にng-requiredを設定してしまうと全て満たさないと満足させられなくなる
			 */
			ctrl.clientPreparationRequired = function() {
				return (ctrl.clientPreparationShowing && ctrl.clientPreparationShowing.indexOf(true) > -1) ? false : true;
			}

		    ctrl.yahoo_snippet_vars = function() {
		        var w = window;
		        w.yahoo_conversion_id = 1000400808;
		        w.yahoo_conversion_label = "yuUXCJfW3HMQkfjHkQM";
		        w.yahoo_conversion_value = 0;
		        w.yahoo_remarketing_only = false;
		    }
		    ctrl.yahoo_report_conversion = function() {
		    	ctrl.yahoo_snippet_vars();
		        window.yahoo_conversion_format = "3";
		        window.yahoo_is_call = true;
		        var opt = new Object();
		        var conv_handler = window['yahoo_trackConversion'];
		        console.log(typeof(conv_handler));
		        if (typeof(conv_handler) == 'function') {
		        	console.log(typeof(conv_handler));
		            conv_handler(opt);
		        }
		    }
			ctrl.goToTop = function () {
				document.body.scrollTop = 0;
				document.documentElement.scrollTop = 0;
			}
			ctrl.onchangeSNSPost = function (snsUsage) {
				if (snsUsage == 2) {
					ctrl.job.snsPostCondition = '0';
					ctrl.job.snsCheckOptionBeforePosting = '0';

				}
			}
		}	
			
	]).config(["datepickerConfig", "datepickerPopupConfig", function(datepickerConfig, datepickerPopupConfig) {
        // カレンダーUIの設定
      angular.extend(datepickerConfig, {
        showWeeks: false,
        formatDay: 'd'
      })

      angular.extend(datepickerPopupConfig, {
        currentText: '今日',
        clearText: 'クリア',
        closeText: '閉じる'
      });
    }]);
})();
